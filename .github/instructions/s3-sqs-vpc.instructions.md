---
applyTo: "s3-sqs-event-control-flow/terraform/modules/vpc/*.tf"
---

# VPC Module

- Maintain private workload subnets, route tables, security groups, VPC endpoints, and VPC endpoint access for Lambda and bastion.
- Preserve all existing VPC outputs and the private network assumptions for RDS, RDS Proxy, Lambda, and SSM.
- Include SQS connectivity through the appropriate private endpoint configuration.
- Keep Lambda and bastion access private; do not add public ingress or public IP behavior.
- Never run Terraform apply or destroy commands.
