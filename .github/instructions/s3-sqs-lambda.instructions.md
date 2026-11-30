---
applyTo: "s3-sqs-event-control-flow/terraform/modules/lambda/*.tf"
---

# Lambda Module

- Maintain dispatcher, processor, loader, and query Lambdas, IAM roles/policies, log groups, S3 notification, and SQS event-source mapping.
- Preserve Java 25 runtime settings, VPC placement, environment variables, retry configuration, and existing memory/timeouts unless explicitly changed.
- Keep IAM permissions narrowly scoped to S3, SQS, Secrets Manager, SES, CloudWatch Logs, and required Lambda invocations.
- Preserve existing Lambda name outputs and update `main.tf` and `outputs.tf` together.
- Never run Terraform apply or destroy commands.
