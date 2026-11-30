---
applyTo: "s3-event-control-flow/terraform/modules/database/*.tf"
---

# Database Module

- Maintain the private MySQL RDS instance and RDS Proxy configuration.
- Preserve Secrets Manager-backed master credentials, TLS for the proxy, private networking, and security-group boundaries.
- Preserve `endpoint`, `proxy_endpoint`, and `secret_arn` outputs.
- Keep database access restricted to the Lambda and bastion security groups; do not expose the database publicly.
- Do not introduce plaintext database passwords or weaken backup/deletion settings without an explicit requirement.
- Never run Terraform apply or destroy commands.
