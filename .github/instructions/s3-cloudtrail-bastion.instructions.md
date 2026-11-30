---
applyTo: "s3-cloud-trail-event-control-flow/terraform/modules/bastion/*.tf"
---

# Bastion Module

- The bastion is an EC2 host accessed through SSM and has no public IP.
- Preserve the Amazon Linux AMI lookup, SSM managed-instance role attachment, instance profile, private subnet placement, and IMDSv2 requirement.
- Preserve the `instance_id` output and existing tags.
- Do not add public ingress or expose SSH unless explicitly requested and appropriately secured.
- Never run Terraform apply or destroy commands.
