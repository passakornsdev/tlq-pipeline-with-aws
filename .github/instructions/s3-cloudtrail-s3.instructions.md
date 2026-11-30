---
applyTo: "s3-cloud-trail-event-control-flow/terraform/modules/s3/*.tf"
---

# S3 Module

- Maintain source and destination buckets with versioning, lifecycle, encryption, public-access blocks, and ownership controls.
- Keep source and destination object lifecycles intentional: source objects expire after one day and destination lifecycle data expires after one day.
- Preserve source and destination bucket names and ARNs through the existing outputs.
- Keep public access blocked and use bucket ARNs for IAM resource scoping.
- Never run Terraform apply or destroy commands.
