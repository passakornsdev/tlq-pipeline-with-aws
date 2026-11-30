---
applyTo: "s3-cloud-trail-event-control-flow/terraform/modules/lambda/*.tf"
---

# Lambda Module

- Maintain dispatcher, processor, loader, and query Lambda functions, IAM roles/policies, log groups, event sources, and retry behavior.
- Preserve Java 25 runtime settings, VPC placement, environment variables, and existing memory/timeouts unless explicitly changed.
- Keep IAM actions and resources narrowly scoped to required S3, Secrets Manager, SES, Logs, and Lambda operations.
- Preserve the existing Lambda name/ARN outputs and update `main.tf` and `outputs.tf` together.
- Never run Terraform apply or destroy commands.
