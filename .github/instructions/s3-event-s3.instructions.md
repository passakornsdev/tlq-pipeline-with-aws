---
applyTo: "s3-event-control-flow/terraform/modules/s3/*.tf"
---

# S3 Module

- Maintain source and destination bucket resources, versioning, lifecycle, encryption, public-access blocks, and ownership controls.
- Keep source and destination object lifecycles intentional: source objects expire after one day and destination lifecycle data also expires after one day.
- Preserve the `source_bucket_name`, `source_bucket_arn`, `destination_bucket_name`, and `destination_bucket_arn` outputs.
- Use the bucket ARN suffix pattern in IAM resources and keep public access blocked.
- Never run Terraform apply or destroy commands.
