---
applyTo: "s3-sqs-event-control-flow/terraform/modules/s3/*.tf"
---

# S3 Module

- Maintain the source bucket, versioning, lifecycle, encryption, public-access block, and ownership controls.
- Preserve the `source_bucket_name` and `source_bucket_arn` outputs.
- Keep public access blocked and the source-object lifecycle intentional.
- Do not add destination-bucket resources here; destination infrastructure is owned by the root or another module as defined by the project.
- Never run Terraform apply or destroy commands.
