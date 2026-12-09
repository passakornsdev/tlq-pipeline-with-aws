| function\_name | configured\_memory\_mb | count\(function\_name\) | min\(runtime\) | avg\(runtime\) | max\(runtime\) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| s3-cloud-trail-event-control-flow-dispatcher | 1769 | 1 | 5720 | 5720.0000 | 5720 |
| s3-cloud-trail-event-control-flow-loader | 640 | 100 | 822 | 1370.7500 | 3523 |
| s3-cloud-trail-event-control-flow-processor | 640 | 1 | 38249 | 38249.0000 | 38249 |
| s3-cloud-trail-event-control-flow-query | 1024 | 1 | 1715 | 1715.0000 | 1715 |


##### Total pipeline execution time: 62414ms

### Estimated Lambda cost (USD)

Estimate uses configured memory, recorded average runtime, x86_64 in us-east-2, and on-demand rates of $0.0000166667 per GB-second plus $0.20 per million requests. It excludes free tier, discounts, and non-Lambda charges such as S3, RDS, and CloudWatch Logs.

| compute cost | request cost | total Lambda cost |
| ---: | ---: | ---: |
| $0.00201957 | $0.00002060 | $0.00204017 |

### Cloud Trail latency ms (excluded cold start)

| min\(cloud\_trail\_latency\_ms\) | avg\(cloud\_trail\_latency\_ms\) | max\(cloud\_trail\_latency\_ms\) |
| :--- | :--- | :--- |
| 4217 | 6952.3974 | 9211 |

### RDS Metrics

![img.png](rds/100K/img.png)

![img_1.png](rds/100K/img_1.png)

![img_2.png](rds/100K/img_2.png)