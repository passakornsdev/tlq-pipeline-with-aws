| function\_name | configured\_memory\_mb | count\(function\_name\) | min\(runtime\) | avg\(runtime\) | max\(runtime\) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| s3-cloud-trail-event-control-flow-dispatcher | 1769 | 1 | 1861 | 1861.0000 | 1861 |
| s3-cloud-trail-event-control-flow-loader | 640 | 10 | 778 | 935.2000 | 1113 |
| s3-cloud-trail-event-control-flow-processor | 640 | 1 | 5199 | 5199.0000 | 5199 |
| s3-cloud-trail-event-control-flow-query | 1024 | 1 | 1273 | 1273.0000 | 1273 |


##### Total pipeline execution time: 20527ms

### Estimated Lambda cost (USD)

Estimate uses configured memory, recorded average runtime, x86_64 in us-east-2, and on-demand rates of $0.0000166667 per GB-second plus $0.20 per million requests. It excludes free tier, discounts, and non-Lambda charges such as S3, RDS, and CloudWatch Logs.

| compute cost | request cost | total Lambda cost |
| ---: | ---: | ---: |
| $0.00022637 | $0.00000260 | $0.00022897 |

### Cloud Trail latency ms (excluded cold start)

| min\(cloud\_trail\_latency\_ms\) | avg\(cloud\_trail\_latency\_ms\) | max\(cloud\_trail\_latency\_ms\) |
| :--- | :--- | :--- |
| 3454 | 6412.1000 | 9220 |

### RDS Metrics

![img.png](rds/10K/img.png)

![img_1.png](rds/10K/img_1.png)

![img_2.png](rds/10K/img_2.png)