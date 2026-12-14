# TLQ Pipeline with AWS

This repository compares three AWS event-control-flow designs for processing CSV data through Java AWS Lambda functions. Each design:

- receives a medical CSV file in an S3 source bucket;
- splits records into batches and validates or transforms the CSV data;
- loads the records into a MySQL database;
- runs an aggregate query; and
- emails the result as a CSV report through Amazon SES.

Client-side application setup is outside this repository overview. Use each module's `AWS_RUNBOOK.md` for deployment and AWS-side testing instructions.

## Architecture

The general AWS architecture is shown below.

![General AWS architecture](diagrams/TQL%20Term%20Project%20Infra%20architecture.jpg)

The detailed infrastructure diagram is also available as an image or editable Draw.io source:

- [Detailed infrastructure diagram](diagrams/TQL%20Term%20Project%20Infra%20Diagram.jpg)
- [Draw.io source](diagrams/TQL%20Term%20Project%20Infra%20Diagram.drawio)

## Implementation Modules

| Module | Event and batching design | Database and loader | Documentation |
| --- | --- | --- | --- |
| [`s3-event-control-flow`](s3-event-control-flow/) | S3 upload triggers the dispatcher; processor Lambdas create 10,000-row JSON batches. | RDS Proxy loads JSON batches into MySQL. | [Module README](s3-event-control-flow/README.md) · [AWS runbook](s3-event-control-flow/AWS_RUNBOOK.md) |
| [`s3-sqs-event-control-flow`](s3-sqs-event-control-flow/) | S3 upload triggers the dispatcher; the dispatcher sends 1,000-row messages to SQS, with a DLQ for failed deliveries. | RDS Proxy loads SQS messages into MySQL. | [Module README](s3-sqs-event-control-flow/README.md) · [AWS runbook](s3-sqs-event-control-flow/AWS_RUNBOOK.md) |
| [`s3-cloud-trail-event-control-flow`](s3-cloud-trail-event-control-flow/) | S3 upload triggers the dispatcher; processor Lambdas create 10,000-row JSON batches. CloudTrail and EventBridge trigger the loader. | RDS Proxy loads CloudTrail/JSON events into MySQL. | [Module README](s3-cloud-trail-event-control-flow/README.md) · [AWS runbook](s3-cloud-trail-event-control-flow/AWS_RUNBOOK.md) |

### S3 Event Control Flow

This design uses direct S3 notifications and Lambda-to-Lambda processing:

1. A CSV upload triggers the dispatcher.
2. The dispatcher splits the file into batches of up to 10,000 records.
3. Processor Lambdas write validated JSON batches to the destination bucket.
4. S3 notifications trigger the loader, which inserts records into MySQL through RDS Proxy.
5. The query Lambda generates an aggregate CSV report and sends it through SES.

Architecture diagram: [Client-side event flow](diagrams/client%20side%20event%20flow.jpg)

### S3/SQS Event Control Flow

This design replaces destination-bucket JSON processing with an SQS queue:

1. A CSV upload triggers the dispatcher.
2. The dispatcher sends batches of up to 1,000 records to SQS.
3. SQS invokes the loader for each message.
4. Failed messages are retried and then sent to the dead-letter queue.
5. The loader inserts records into MySQL through RDS Proxy, and the query Lambda emails the aggregate report.

Architecture diagram: [Client-side event flow](diagrams/client%20side%20event%20flow.jpg)

### S3 CloudTrail Event Control Flow

This design adds CloudTrail and EventBridge between destination-object creation and the loader:

1. A CSV upload directly triggers the dispatcher.
2. Processor Lambdas write 10,000-record JSON batches to the destination bucket.
3. CloudTrail records destination-bucket write events.
4. An EventBridge rule invokes the loader for matching JSON objects.
5. The loader inserts records into MySQL through RDS Proxy, and the query Lambda emails the aggregate report.

## How to Run a Module

Each implementation is self-contained under its module directory. The general AWS-side workflow is:

1. Enter the selected module directory.
2. Review its prerequisites and local module README.
3. Configure the module's `terraform.tfvars` and SES identities.
4. Build the Java Lambdas with Maven.
5. Initialize and validate the Terraform configuration.
6. Plan and deploy the module in AWS.
7. Upload the supplied CSV fixture and inspect Terraform outputs and Lambda logs.
8. Clean up the module resources after testing.

Detailed commands for configuration, deployment, testing, logs, and cleanup are in the module-local `AWS_RUNBOOK.md`:

- [S3 event control flow runbook](s3-event-control-flow/AWS_RUNBOOK.md)
- [S3/SQS event control flow runbook](s3-sqs-event-control-flow/AWS_RUNBOOK.md)
- [S3 CloudTrail event control flow runbook](s3-cloud-trail-event-control-flow/AWS_RUNBOOK.md)

## Common Prerequisites

- Java 25
- Maven 3.9 or later
- Terraform 1.5 or later
- AWS CLI and credentials for the target account and region
- Verified SES sender and, for SES sandbox accounts, verified recipient identities

Region, bucket naming, database access, and cleanup requirements vary by module and are documented in each AWS runbook.