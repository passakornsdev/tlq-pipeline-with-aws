---
applyTo: "s3-event-control-flow/terraform/modules/lambda/*.tf"
---

# Lambda Module

- Maintain dispatcher, processor, loader, and query Lambda functions, their IAM roles/policies, log groups, event sources, and retry behavior.
- Preserve Java 25 runtime settings, VPC placement, environment variable names, and existing function memory/timeouts unless an explicit change requires otherwise.
- Keep IAM permissions scoped to the source/destination buckets, database secret, CloudWatch Logs, and required Lambda invocations.
- Preserve the existing four Lambda name outputs and update both `main.tf` and `outputs.tf` for output changes.
- Never run Terraform apply or destroy commands.
