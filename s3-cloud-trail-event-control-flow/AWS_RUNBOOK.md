# AWS Deployment and Test Runbook

This guide deploys and tests the S3 CloudTrail event-control-flow pipeline in `us-west-2`. Change the region consistently if you use another AWS region. The source CSV upload still invokes the dispatcher directly through S3 notifications; CloudTrail data events and EventBridge are used only for the destination JSON loader trigger.

## Prerequisites

- Java 25 and Maven 3.9 or later
- Terraform 1.5 or later
- AWS CLI authenticated with a profile that can create S3, CloudTrail, EventBridge, Lambda, IAM, and CloudWatch resources
- Three globally unique S3 bucket names: source, destination, and CloudTrail logs

Confirm that the AWS CLI is using the intended account:

```bash
aws sts get-caller-identity --profile default --region us-west-2
```

## Configure Terraform

Create a local Terraform variables file from the checked-in example:

```bash
cd terraform
cp terraform.tfvars.example terraform.tfvars
```

Edit `terraform.tfvars` with your region and globally unique bucket base names:

```hcl
aws_region              = "us-west-2"
source_bucket_name      = "my-unique-csv-source"
destination_bucket_name = "my-unique-json-destination"
cloudtrail_log_bucket_name = "my-unique-cloudtrail-logs"
ses_from_email          = "verified-sender@example.com"
ses_to_email            = "recipient@example.com"
```

Terraform appends the deployment creation date in `YYYYMMDD` format to each base name. The date remains stable for the Terraform state after creation. CloudTrail writes logs to the dedicated log bucket, and the trail records write-only S3 object data events for the destination bucket.
The loader connects through RDS Proxy to a single-AZ MySQL RDS instance. RDS manages the `admin` password in Secrets Manager, and the Lambda functions read that secret at runtime using their `DB_SECRET_ARN` environment variable.

`terraform.tfvars` is ignored by Git, so account-specific bucket base names are not committed.

## Verify SES before deployment

The query Lambda emails the aggregate CSV report through Amazon SES. Complete these checks in the same Region configured by `aws_region`:

1. Verify the `ses_from_email` address or its domain in SES.
2. If the SES account is in the sandbox, verify `ses_to_email` as well. Request production access if the recipient does not use a verified identity.
3. Confirm the query Lambda execution role can call `ses:SendRawEmail`.
4. Confirm the SES API interface endpoint is available. Terraform creates `com.amazonaws.<region>.email` with private DNS and allows HTTPS from the Lambda security group.

SES identity verification and sandbox status are Region-specific. The sender and recipient values are passed to the query Lambda as `SES_FROM_EMAIL` and `SES_TO_EMAIL`.


Build the Lambda and deploy AWS Infrastructure

```bash
mvn package

terraform -chdir=terraform init -upgrade
terraform -chdir=terraform fmt -check
terraform -chdir=terraform validate

terraform -chdir=terraform plan -out=tfplan -input=false

terraform -chdir=terraform apply -input=false tfplan
```

Record the deployed resource names:

```bash
terraform -chdir=terraform output
```

## Connect to MySQL through RDS Proxy from your machine

Terraform creates an SSM-managed bastion host without inbound SSH access. The bastion instance ID is available from Terraform:

```bash
AWS_REGION="us-east-2"
BASTION_INSTANCE=$(terraform -chdir=terraform output -raw bastion_instance_id)
PROXY_ENDPOINT=$(terraform -chdir=terraform output -raw database_proxy_endpoint)

echo "DB password: $(aws secretsmanager get-secret-value --secret-id "$(terraform -chdir=terraform output -raw database_secret_arn)" --query SecretString --output text | jq -r .password)"

aws ssm start-session \
  --target "${BASTION_INSTANCE}" \
  --document-name AWS-StartPortForwardingSessionToRemoteHost \
  --parameters "{\"host\":[\"${PROXY_ENDPOINT}\"],\"portNumber\":[\"3306\"],\"localPortNumber\":[\"13306\"]}" \
  --region "${AWS_REGION}"
```

Keep the session open. Configure a MySQL data source in your IDE with host `127.0.0.1`, port `13306`, database `tlq`, and the `admin` credentials stored in the Secrets Manager secret from `database_secret_arn`. Enable SSL/TLS.

## Exercise the full pipeline

Set shell variables from Terraform outputs and upload the supplied CSV fixture:

```bash
AWS_REGION="us-west-2"
SOURCE_BUCKET=$(terraform -chdir=terraform output -raw source_bucket_name)
DESTINATION_BUCKET=$(terraform -chdir=terraform output -raw destination_bucket_name)

aws s3 cp 1K_RECORDS.csv \
  "s3://${SOURCE_BUCKET}/1K_RECORDS.csv" \
  --region "${AWS_REGION}"
```

The source bucket's direct S3 notification invokes the dispatcher. It counts data lines after the header and invokes the processor asynchronously for each group of at most 10,000 lines.

Wait for the dispatcher and processor, then allow CloudTrail to record the destination write and EventBridge to invoke the loader. List the generated JSON batches:

```bash
aws s3 ls "s3://${DESTINATION_BUCKET}/converted/" \
  --recursive \
  --region "${AWS_REGION}"
```

Each output is a JSON object. `headers` contains the validated CSV column names, and each array in `content` contains one data row in that column order; the CSV header row is not included in `content`. This abbreviated example shows three columns:

```json
{
  "headers": ["Change_Type", "Covered_Recipient_Type", "Teaching_Hospital_CCN"],
  "content": [
    ["...", "...", "..."]
  ]
}
```

## Inspect Lambda logs

Get the names of the deployed functions:

```bash
DISPATCHER_FUNCTION=$(terraform -chdir=terraform output -raw dispatcher_lambda_name)
PROCESSOR_FUNCTION=$(terraform -chdir=terraform output -raw processor_lambda_name)

aws logs tail /aws/lambda/${DISPATCHER_FUNCTION} --since 15m
aws logs tail /aws/lambda/${PROCESSOR_FUNCTION} --since 15m
```

The dispatcher logs report the source object’s data-line and batch counts. The processor logs report each destination JSON object and its record count.

The loader listens for `converted/*.json` objects and inserts each batch into the MySQL database. It creates the `payments_raw` and `loaded_destination_objects` tables on first load, uses the destination prefix as `run_id`, and skips duplicate notifications for an already-loaded object:

```bash
LOADER_FUNCTION=$(terraform -chdir=terraform output -raw loader_lambda_name)
aws logs tail /aws/lambda/${LOADER_FUNCTION} --since 15m
```

Check the CloudTrail trail and EventBridge rule if the loader is not invoked:

```bash
CLOUDTRAIL_TRAIL=$(terraform -chdir=terraform output -raw cloudtrail_trail_name)
LOADER_RULE=$(terraform -chdir=terraform output -raw destination_loader_event_rule_name)
AWS_REGION="us-west-2"

aws cloudtrail get-trail-status --name "${CLOUDTRAIL_TRAIL}" --region "${AWS_REGION}"
aws events describe-rule --name "${LOADER_RULE}" --region "${AWS_REGION}"
```

## Confirm Terraform state

After testing, verify the deployed AWS resources match the local configuration:

```bash
terraform -chdir=terraform plan -detailed-exitcode -input=false
```

An exit code of `0` and `No changes` means there is no drift.

## Clean up

The source and destination buckets have versioning suspended, so delete all object versions and delete markers before destroying the infrastructure. Run the following for each bucket:

```bash
SOURCE_BUCKET=$(terraform -chdir=terraform output -raw source_bucket_name)
DESTINATION_BUCKET=$(terraform -chdir=terraform output -raw destination_bucket_name)
AWS_REGION='us-east-2'

for BUCKET in "${SOURCE_BUCKET}" "${DESTINATION_BUCKET}"; do
  aws s3api list-object-versions \
    --bucket "${BUCKET}" \
    --query '{Objects: [Versions[].{Key: Key, VersionId: VersionId}, DeleteMarkers[].{Key: Key, VersionId: VersionId}][]}' \
    --output json \
    --region "${AWS_REGION}" > "/tmp/${BUCKET}-objects.json"

  if [ "$(jq '.Objects | length' "/tmp/${BUCKET}-objects.json")" -gt 0 ]; then
    aws s3api delete-objects \
      --bucket "${BUCKET}" \
      --delete "file:///tmp/${BUCKET}-objects.json" \
      --region "${AWS_REGION}"
  fi

  rm "/tmp/${BUCKET}-objects.json"
done
```

The cleanup command requires `jq`, which is available by default on current macOS systems. For buckets with more than 1,000 versions or delete markers, repeat the command until the bucket is empty.

Stop CloudTrail logging and empty its log bucket before destroying the infrastructure:

```bash
CLOUDTRAIL_TRAIL=$(terraform -chdir=terraform output -raw cloudtrail_trail_name)
CLOUDTRAIL_LOG_BUCKET=$(terraform -chdir=terraform output -raw cloudtrail_log_bucket_name)
AWS_REGION="us-west-2"
aws cloudtrail stop-logging --name "${CLOUDTRAIL_TRAIL}" --region "${AWS_REGION}"
aws s3 rm "s3://${CLOUDTRAIL_LOG_BUCKET}" --recursive --region "${AWS_REGION}"
```

Then destroy the deployed infrastructure:

```bash
terraform -chdir=terraform destroy
```
