---
applyTo: "s3-cloud-trail-event-control-flow/terraform/modules/database/*.tf"
---

# Database Module

- Maintain the private MySQL RDS instance and RDS Proxy configuration.
- Preserve Secrets Manager-backed credentials, proxy TLS, private networking, and access limited to Lambda and bastion security groups.
- Preserve `endpoint`, `proxy_endpoint`, and `secret_arn` outputs.
- Keep the database publicly inaccessible and do not add plaintext credentials.
- Never run Terraform apply or destroy commands.
