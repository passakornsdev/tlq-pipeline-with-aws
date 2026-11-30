output "source_bucket_name" {
  description = "CSV upload bucket name."
  value       = module.s3.source_bucket_name
}

output "destination_bucket_name" {
  description = "JSON batch output bucket name."
  value       = module.s3.destination_bucket_name
}

output "cloudtrail_log_bucket_name" {
  description = "CloudTrail log bucket name."
  value       = aws_s3_bucket.cloudtrail_logs.bucket
}

output "cloudtrail_trail_name" {
  description = "Name of the CloudTrail trail recording destination bucket data events."
  value       = aws_cloudtrail.destination_data_events.name
}

output "destination_loader_event_rule_name" {
  description = "EventBridge rule routing CloudTrail destination object writes to the loader."
  value       = aws_cloudwatch_event_rule.destination_loader.name
}

output "dispatcher_lambda_name" {
  description = "Name of the source S3 event dispatcher Lambda function."
  value       = module.lambda.dispatcher_lambda_name
}

output "processor_lambda_name" {
  description = "Name of the batch processor Lambda function."
  value       = module.lambda.processor_lambda_name
}

output "loader_lambda_name" {
  description = "Name of the destination JSON loader Lambda function."
  value       = module.lambda.loader_lambda_name
}

output "query_lambda_name" {
  description = "Name of the payment aggregate query Lambda function."
  value       = module.lambda.query_lambda_name
}

output "database_endpoint" {
  description = "Single-AZ MySQL RDS instance endpoint."
  value       = module.database.endpoint
}

output "database_proxy_endpoint" {
  description = "RDS Proxy endpoint used by the Lambda functions."
  value       = module.database.proxy_endpoint
}

output "database_secret_arn" {
  description = "ARN of the RDS-managed Secrets Manager database credentials secret."
  value       = module.database.secret_arn
}

output "bastion_instance_id" {
  description = "SSM target instance ID for RDS Proxy port forwarding."
  value       = module.bastion.instance_id
}
