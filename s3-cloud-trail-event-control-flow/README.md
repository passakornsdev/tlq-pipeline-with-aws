# S3 CloudTrail Event Control Flow

Terraform deploys the CSV pipeline with a source bucket, a JSON destination bucket, and a CloudTrail log bucket:

1. Uploading a `.csv` file to the source bucket invokes the dispatcher through a direct S3 bucket notification.
2. The dispatcher counts physical data lines after the header and asynchronously invokes the processor once per 10,000 lines.
3. Each processor stores its assigned rows as a JSON object with validated CSV `headers` and `content` rows (arrays aligned to those headers; the CSV header is not repeated in `content`).
4. CloudTrail records destination-bucket `PutObject` data events; an EventBridge rule routes `converted/*.json` events to the loader Lambda, which inserts each batch into Aurora MySQL.
5. After the final successful load, the query Lambda emails an aggregate CSV report through SES.

The CloudTrail trail records write-only S3 object data events for the destination bucket only. Data-event recording may incur CloudTrail charges; the source CSV trigger remains a direct S3 notification.

## Prerequisites

- Java 25 and Maven 3.9+
- Terraform 1.5+
- AWS credentials configured for the selected region
- SES Identity (Both Sender and Receiver)

## Deploy & Test
See `AWS_RUNBOOK.md` for CloudTrail configuration, deployment, testing, and cleanup instructions.

You can just click on green double arrow button

![img.png](img.png)

There is 1K records test data in the project, if you want more rows you can get it from https://faculty.washington.edu/wlloyd/courses/tcss562/project/tlq/medical_records_data/.

Put the file on the source bucket and you should receive an email with a CSV file.

### SES prerequisites

Before deploying the query email flow:

- Verify `SES_FROM_EMAIL` or its domain in the same AWS Region used by the query Lambda.
- If the SES account is still in the sandbox, verify `SES_TO_EMAIL` too, or request production access to send to unverified recipients.
- Confirm the query Lambda role has `ses:SendRawEmail`.
- Confirm that the SES interface endpoint is available before sending mail. Terraform creates the `com.amazonaws.<region>.email` interface endpoint for the query Lambda.