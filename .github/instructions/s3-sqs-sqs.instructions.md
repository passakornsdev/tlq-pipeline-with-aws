---
applyTo: "s3-sqs-event-control-flow/terraform/modules/sqs/*.tf"
---

# SQS Module

- Maintain the batches queue and dead-letter queue relationship.
- Preserve `queue_url` and `queue_arn` outputs.
- Keep the redrive policy and retry/visibility settings intact unless an explicit change is requested.
- Use `project_name` consistently in queue names and apply `tags` to both queues.
- Never run Terraform apply or destroy commands.
