# Project Instructions

- Do not add unit tests to this project unless the user explicitly requests them.
- Never run `terraform apply`, `terraform destroy`, or any other command that deploys or destroys infrastructure. Planning, formatting, validation, and read-only inspection are allowed.
- Preserve existing Terraform module interfaces unless the requested change explicitly requires an interface update.
- Run `terraform fmt -check -recursive` for formatting checks and `terraform validate` for module or root configuration validation where dependencies are initialized.
