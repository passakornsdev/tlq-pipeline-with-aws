package com.passakornsdev.tlq.csv.load;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.passakornsdev.tlq.csv.database.DatabaseConfig;
import com.passakornsdev.tlq.csv.database.PipelineInfoRepository;
import com.passakornsdev.tlq.csv.database.SaafInvocationRecorder;
import com.passakornsdev.tlq.csv.saaf.Inspector;
import com.passakornsdev.tlq.csv.transform.BatchPayload;
import java.io.IOException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvocationType;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import static com.passakornsdev.tlq.csv.util.CommonValidator.requiredEnvironmentVariable;

public class LoadHandler implements RequestHandler<Map<String, Object>, Void> {
    private final S3Client s3Client;
    private final LambdaClient lambdaClient;
    private final ObjectMapper objectMapper;
    private final LoadRepository repository;
    private final PipelineInfoRepository pipelineInfoRepository;
    private final SaafInvocationRecorder invocationRecorder;
    private final String queryFunctionName;

    public LoadHandler() {
        this(
            S3Client.create(),
            LambdaClient.create(),
            new ObjectMapper(),
            DatabaseConfig.fromEnvironment(),
            requiredEnvironmentVariable("QUERY_FUNCTION_NAME")
        );
    }

    private LoadHandler(
        S3Client s3Client,
        LambdaClient lambdaClient,
        ObjectMapper objectMapper,
        DatabaseConfig databaseConfig,
        String queryFunctionName
    ) {
        this(
            s3Client,
            lambdaClient,
            objectMapper,
            new LoadRepository(databaseConfig),
            new PipelineInfoRepository(databaseConfig),
            new SaafInvocationRecorder(databaseConfig),
            queryFunctionName
        );
    }

    LoadHandler(
        S3Client s3Client,
        LambdaClient lambdaClient,
        ObjectMapper objectMapper,
        LoadRepository repository,
        PipelineInfoRepository pipelineInfoRepository,
        SaafInvocationRecorder invocationRecorder,
        String queryFunctionName
    ) {
        this.s3Client = s3Client;
        this.lambdaClient = lambdaClient;
        this.objectMapper = objectMapper;
        this.repository = repository;
        this.pipelineInfoRepository = pipelineInfoRepository;
        this.invocationRecorder = invocationRecorder;
        this.queryFunctionName = queryFunctionName;
    }

    @Override
    public Void handleRequest(Map<String, Object> input, Context context) {
        Inspector inspector = new Inspector();
        Throwable failure = null;
        try {
            return processRequest(objectMapper.valueToTree(input), context, inspector);
        } catch (RuntimeException | Error exception) {
            failure = exception;
            throw exception;
        } finally {
            invocationRecorder.record(inspector, context, failure);
        }
    }

    private Void processRequest(JsonNode event, Context context, Inspector inspector) {
        inspector.inspectContainer();
        CloudTrailS3Object objectEvent = parseEvent(event);
        recordCloudTrailLatency(objectEvent, context, inspector);

        String bucket = objectEvent.bucket();
        String objectKey = objectEvent.objectKey();
        String runId = LoadObjectKey.runId(objectKey);
        DestinationObject destinationObject = readRecords(bucket, objectKey, objectEvent.versionId());
        List<List<String>> content = destinationObject.content();
        boolean loaded = repository.loadIfNew(objectKey, runId, content);
        boolean queryTriggered = pipelineInfoRepository.recordSuccessfulBatchAndShouldQuery(
            destinationObject.pipelineId(),
            LoadObjectKey.batchUuid(objectKey)
        );
        if (queryTriggered) {
            invokeQuery();
        }
        context.getLogger().log(
            "%s %d records from s3://%s/%s with run_id=%s%s%n"
                .formatted(
                    loaded ? "Loaded" : "Upserted duplicate",
                    content.size(),
                    bucket,
                    objectKey,
                    runId,
                    queryTriggered ? "; triggered aggregate query" : ""
                )
        );
        return null;
    }

    private CloudTrailS3Object parseEvent(JsonNode event) {
        JsonNode detail = event == null ? null : event.get("detail");
        if (detail == null || !detail.isObject()) {
            throw new IllegalArgumentException("CloudTrail EventBridge event must contain an object detail");
        }

        String eventSource = requiredText(detail, "eventSource");
        if (!"s3.amazonaws.com".equals(eventSource)) {
            throw new IllegalArgumentException("Unsupported CloudTrail event source: " + eventSource);
        }
        String eventName = requiredText(detail, "eventName");
        if (!"PutObject".equals(eventName)) {
            throw new IllegalArgumentException("Unsupported CloudTrail S3 event: " + eventName);
        }

        JsonNode requestParameters = detail.get("requestParameters");
        if (requestParameters == null || !requestParameters.isObject()) {
            throw new IllegalArgumentException("CloudTrail S3 event must contain requestParameters");
        }
        String bucket = requiredText(requestParameters, "bucketName");
        String objectKey = requiredText(requestParameters, "key");

        JsonNode responseElements = detail.get("responseElements");
        String versionId = optionalText(responseElements, "x-amz-version-id");
        String eventTimeValue = optionalText(detail, "eventTime");
        Instant eventTime = null;
        if (eventTimeValue != null) {
            try {
                eventTime = Instant.parse(eventTimeValue);
            } catch (DateTimeParseException exception) {
                throw new IllegalArgumentException("Invalid CloudTrail eventTime: " + eventTimeValue, exception);
            }
        }
        return new CloudTrailS3Object(bucket, objectKey, versionId, eventTime);
    }

    private String requiredText(JsonNode node, String fieldName) {
        String value = optionalText(node, fieldName);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("CloudTrail S3 event is missing " + fieldName);
        }
        return value;
    }

    private String optionalText(JsonNode node, String fieldName) {
        if (node == null) {
            return null;
        }
        JsonNode value = node.get(fieldName);
        return value != null && value.isTextual() ? value.textValue() : null;
    }

    private void recordCloudTrailLatency(
        CloudTrailS3Object event,
        Context context,
        Inspector inspector
    ) {
        if (event.eventTime() == null) {
            inspector.addAttribute("cloudTrailLatencyMs", null);
            context.getLogger().log(
                "CloudTrail event %s has no event time; latency will be stored as NULL.%n"
                    .formatted(context.getAwsRequestId())
            );
            return;
        }

        Object startTimeMetric = inspector.getAttribute("startTime");
        if (!(startTimeMetric instanceof Number startTime)) {
            throw new IllegalStateException("SAAF startTime is unavailable");
        }
        inspector.addAttribute(
            "cloudTrailLatencyMs",
            startTime.longValue() - event.eventTime().toEpochMilli()
        );
    }

    private DestinationObject readRecords(String bucket, String objectKey, String versionId) {
        GetObjectRequest.Builder request = GetObjectRequest.builder()
            .bucket(bucket)
            .key(objectKey);
        if (versionId != null && !versionId.isBlank()) {
            request.versionId(versionId);
        }

        try (ResponseInputStream<GetObjectResponse> input = s3Client.getObject(request.build())) {
            JsonNode payload = objectMapper.readTree(input);
            if (payload == null || !payload.isObject()) {
                throw new IllegalArgumentException("Destination JSON must be an object");
            }
            String pipelineIdValue = input.response().metadata().get("pipeline-id");
            if (pipelineIdValue == null || pipelineIdValue.isBlank()) {
                throw new IllegalArgumentException("Destination object is missing pipeline-id metadata");
            }
            long pipelineId;
            try {
                pipelineId = Long.parseLong(pipelineIdValue);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Destination object has an invalid pipeline-id metadata value", exception);
            }
            if (pipelineId <= 0) {
                throw new IllegalArgumentException("Destination object pipeline ID must be positive");
            }
            List<String> headers = readStringArray(payload.get("headers"), "headers");
            JsonNode contentNode = payload.get("content");
            if (contentNode == null || !contentNode.isArray()) {
                throw new IllegalArgumentException("JSON content must be an array of data rows");
            }
            List<List<String>> content = new ArrayList<>(contentNode.size());
            for (int index = 0; index < contentNode.size(); index++) {
                content.add(readStringArray(contentNode.get(index), "content row %d".formatted(index)));
            }
            BatchPayload batch = new BatchPayload(headers, content);
            return new DestinationObject(batch.validatedContent(), pipelineId);
        } catch (IOException exception) {
            throw new IllegalStateException(
                "Unable to read destination object s3://%s/%s".formatted(bucket, objectKey),
                exception
            );
        }
    }

    private List<String> readStringArray(JsonNode node, String description) {
        if (node == null || !node.isArray()) {
            throw new IllegalArgumentException("JSON %s must be an array".formatted(description));
        }
        List<String> values = new ArrayList<>(node.size());
        for (int index = 0; index < node.size(); index++) {
            JsonNode value = node.get(index);
            if (!value.isTextual()) {
                throw new IllegalArgumentException(
                    "JSON %s value %d must be a string".formatted(description, index)
                );
            }
            values.add(value.textValue());
        }
        return values;
    }

    private void invokeQuery() {
        lambdaClient.invoke(InvokeRequest.builder()
            .functionName(queryFunctionName)
            .invocationType(InvocationType.EVENT)
            .payload(SdkBytes.fromUtf8String("{}"))
            .build());
    }

    private record CloudTrailS3Object(
        String bucket,
        String objectKey,
        String versionId,
        Instant eventTime
    ) {
    }

    private record DestinationObject(List<List<String>> content, long pipelineId) {
    }
}
