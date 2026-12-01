locals {
  deployment_date            = formatdate("YYYYMMDD", time_static.deployment_date.rfc3339)
  source_bucket_name         = "${var.source_bucket_name}-${local.deployment_date}"
  destination_bucket_name    = "${var.destination_bucket_name}-${local.deployment_date}"
  cloudtrail_log_bucket_name = "${var.cloudtrail_log_bucket_name}-${local.deployment_date}"
  common_tags = merge(var.tags, {
    Project = var.project_name
  })
}

resource "time_static" "deployment_date" {}

module "vpc" {
  source = "./modules/vpc"

  aws_region   = var.aws_region
  project_name = var.project_name
  tags         = local.common_tags
}

module "s3" {
  source = "./modules/s3"

  source_bucket_name      = local.source_bucket_name
  destination_bucket_name = local.destination_bucket_name
  tags                    = local.common_tags
}

module "bastion" {
  source = "./modules/bastion"

  project_name      = var.project_name
  vpc_id            = module.vpc.vpc_id
  subnet_id         = module.vpc.primary_subnet_id
  security_group_id = module.vpc.bastion_security_group_id
  tags              = local.common_tags
}

module "lambda" {
  source = "./modules/lambda"

  project_name             = var.project_name
  source_bucket_name       = module.s3.source_bucket_name
  source_bucket_arn        = module.s3.source_bucket_arn
  destination_bucket_name  = module.s3.destination_bucket_name
  destination_bucket_arn   = module.s3.destination_bucket_arn
  subnet_ids               = [module.vpc.primary_subnet_id]
  lambda_security_group_id = module.vpc.lambda_security_group_id
  db_host                  = module.database.proxy_endpoint
  db_port                  = var.db_port
  db_name                  = var.db_name
  db_secret_arn            = module.database.secret_arn
  ses_from_email           = var.ses_from_email
  ses_to_email             = var.ses_to_email
  lambda_filename          = "${path.root}/../target/s3-cloud-trail-event-control-flow-lambda.jar"
  tags                     = local.common_tags
}

module "database" {
  source = "./modules/database"

  project_name              = var.project_name
  instance_class            = var.db_instance_class
  database_name             = var.db_name
  availability_zone         = module.vpc.primary_availability_zone
  subnet_ids                = module.vpc.database_subnet_ids
  vpc_id                    = module.vpc.vpc_id
  lambda_security_group_id  = module.vpc.lambda_security_group_id
  bastion_security_group_id = module.vpc.bastion_security_group_id
  tags                      = local.common_tags
}

data "aws_caller_identity" "current" {}

resource "aws_s3_bucket" "cloudtrail_logs" {
  bucket = local.cloudtrail_log_bucket_name
  tags   = local.common_tags
}

resource "aws_s3_bucket_public_access_block" "cloudtrail_logs" {
  bucket                  = aws_s3_bucket.cloudtrail_logs.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_server_side_encryption_configuration" "cloudtrail_logs" {
  bucket = aws_s3_bucket.cloudtrail_logs.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}

resource "aws_s3_bucket_policy" "cloudtrail_logs" {
  bucket = aws_s3_bucket.cloudtrail_logs.id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Sid       = "AWSCloudTrailAclCheck"
        Effect    = "Allow"
        Principal = { Service = "cloudtrail.amazonaws.com" }
        Action    = "s3:GetBucketAcl"
        Resource  = aws_s3_bucket.cloudtrail_logs.arn
      },
      {
        Sid       = "AWSCloudTrailWrite"
        Effect    = "Allow"
        Principal = { Service = "cloudtrail.amazonaws.com" }
        Action    = "s3:PutObject"
        Resource  = "${aws_s3_bucket.cloudtrail_logs.arn}/AWSLogs/${data.aws_caller_identity.current.account_id}/*"
        Condition = {
          StringEquals = {
            "s3:x-amz-acl" = "bucket-owner-full-control"
          }
        }
      }
    ]
  })
}

resource "aws_cloudtrail" "destination_data_events" {
  name                          = "${var.project_name}-destination-data-events"
  s3_bucket_name                = aws_s3_bucket.cloudtrail_logs.id
  enable_logging                = true
  enable_log_file_validation    = true
  is_multi_region_trail         = false
  include_global_service_events = false
  tags                          = local.common_tags

  event_selector {
    include_management_events = false
    read_write_type           = "WriteOnly"

    data_resource {
      type   = "AWS::S3::Object"
      values = ["${module.s3.destination_bucket_arn}/"]
    }
  }

  depends_on = [aws_s3_bucket_policy.cloudtrail_logs]
}

resource "aws_cloudwatch_event_rule" "destination_loader" {
  name        = "${var.project_name}-destination-loader"
  description = "Route CloudTrail destination-bucket JSON writes to the loader Lambda."
  event_pattern = jsonencode({
    source        = ["aws.s3"]
    "detail-type" = ["AWS API Call via CloudTrail"]
    detail = {
      eventSource = ["s3.amazonaws.com"]
      eventName   = ["PutObject"]
      requestParameters = {
        bucketName = [module.s3.destination_bucket_name]
        key        = [{ wildcard = "converted/*.json" }]
      }
    }
  })
  tags = local.common_tags
}

resource "aws_cloudwatch_event_target" "destination_loader" {
  rule      = aws_cloudwatch_event_rule.destination_loader.name
  target_id = "DestinationLoader"
  arn       = module.lambda.loader_lambda_arn

  retry_policy {
    maximum_event_age_in_seconds = 1800
    maximum_retry_attempts       = 0
  }

  depends_on = [aws_lambda_permission.destination_eventbridge_invokes_loader]
}

resource "aws_lambda_permission" "destination_eventbridge_invokes_loader" {
  statement_id  = "AllowDestinationEventBridgeInvocation"
  action        = "lambda:InvokeFunction"
  function_name = module.lambda.loader_lambda_name
  principal     = "events.amazonaws.com"
  source_arn    = aws_cloudwatch_event_rule.destination_loader.arn
}
