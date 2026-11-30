---
applyTo: "s3-event-control-flow/terraform/modules/vpc/*.tf"
---

# VPC Module

- Maintain private workload subnets, route tables, security groups, VPC interface/gateway endpoints, and the existing moved blocks.
- Preserve public outputs: `vpc_id`, `primary_subnet_id`, `primary_availability_zone`, `database_subnet_ids`, `lambda_security_group_id`, and `bastion_security_group_id`.
- Keep Lambda and bastion access private; do not add public ingress or public IP behavior.
- When changing CIDRs or subnet counts, update availability-zone indexing and dependent database/VPC module assumptions.
- Never run Terraform apply or destroy commands.
