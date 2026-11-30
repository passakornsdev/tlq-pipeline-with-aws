variable "aws_region" {
  description = "AWS region in which to deploy the resources."
  type        = string
}

variable "project_name" {
  description = "Prefix used for Lambda function names and resource tags."
  type        = string
  default     = "s3-cloud-trail-event-control-flow"
}

variable "source_bucket_name" {
  description = "Base name for the bucket receiving CSV uploads; Terraform appends the deployment date."
  type        = string

  validation {
    condition     = length(var.source_bucket_name) <= 54
    error_message = "source_bucket_name must be at most 54 characters to allow the -YYYYMMDD suffix."
  }
}

variable "destination_bucket_name" {
  description = "Base name for the bucket receiving JSON batch output; Terraform appends the deployment date."
  type        = string

  validation {
    condition     = length(var.destination_bucket_name) <= 54
    error_message = "destination_bucket_name must be at most 54 characters to allow the -YYYYMMDD suffix."
  }
}

variable "cloudtrail_log_bucket_name" {
  description = "Base name for the bucket receiving CloudTrail logs; Terraform appends the deployment date."
  type        = string

  validation {
    condition     = length(var.cloudtrail_log_bucket_name) <= 54
    error_message = "cloudtrail_log_bucket_name must be at most 54 characters to allow the -YYYYMMDD suffix."
  }
}

variable "tags" {
  description = "Additional tags to apply to supported resources."
  type        = map(string)
  default     = {}
}

variable "db_instance_class" {
  description = "Instance class for the single-AZ MySQL RDS instance."
  type        = string
  default     = "db.m7g.xlarge"
}

variable "db_port" {
  description = "MySQL port exposed to the loader Lambda."
  type        = number
  default     = 3306
}

variable "db_name" {
  description = "MySQL database name used by the loader Lambda."
  type        = string
  default     = "tlq"
}

variable "ses_from_email" {
  description = "Verified SES sender email address."
  type        = string
}

variable "ses_to_email" {
  description = "SES recipient email address."
  type        = string
}
