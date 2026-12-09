| function\_name | configured\_memory\_mb | count\(function\_name\) | min\(runtime\) | avg\(runtime\) | max\(runtime\) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| s3-cloud-trail-event-control-flow-dispatcher | 1769 | 1 | 42606 | 42606.0000 | 42606 |
| s3-cloud-trail-event-control-flow-loader | 640 | 1000 | 754 | 1878.4460 | 6631 |
| s3-cloud-trail-event-control-flow-processor | 640 | 10 | 30143 | 36088.0000 | 38722 |
| s3-cloud-trail-event-control-flow-query | 1024 | 1 | 5650 | 5650.0000 | 5650 |

##### Total pipeline execution time: 100520ms

### Estimated Lambda cost (USD)

Estimate uses configured memory, recorded average runtime, x86_64 in us-east-2, and on-demand rates of $0.0000166667 per GB-second plus $0.20 per million requests. It excludes free tier, discounts, and non-Lambda charges such as S3, RDS, and CloudWatch Logs.

| compute cost | request cost | total Lambda cost |
| ---: | ---: | ---: |
| $0.02464725 | $0.00020240 | $0.02484965 |

### Cloud Trail latency ms (excluded cold start)

| min\(cloud\_trail\_latency\_ms\) | avg\(cloud\_trail\_latency\_ms\) | max\(cloud\_trail\_latency\_ms\) |
| :--- | :--- | :--- |
| 2860 | 6894.1175 | 10454 |

### RDS Metrics

![img_2.png](rds/1M/img_2.png)

![img_1.png](rds/1M/img_1.png)

![img.png](rds/1M/img.png)