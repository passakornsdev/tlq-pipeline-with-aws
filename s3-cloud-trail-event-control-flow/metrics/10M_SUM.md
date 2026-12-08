| function\_name | configured\_memory\_mb | count\(function\_name\) | min\(runtime\) | avg\(runtime\) | max\(runtime\) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| s3-cloud-trail-event-control-flow-dispatcher | 1769 | 1 | 460453 | 460453.0000 | 460453 |
| s3-cloud-trail-event-control-flow-loader | 640 | 10818 | 766 | 53146.9950 | 164518 |
| s3-cloud-trail-event-control-flow-processor | 640 | 109 | 7442 | 36540.3486 | 40760 |
| s3-cloud-trail-event-control-flow-query | 1024 | 1 | 265160 | 265160.0000 | 265160 |


##### Total pipeline execution time: 2451113ms

### Estimated Lambda cost (USD)

Estimate uses configured memory, recorded average runtime, x86_64 in us-east-2, and on-demand rates of $0.0000166667 per GB-second plus $0.20 per million requests. It excludes free tier, discounts, and non-Lambda charges such as S3, RDS, and CloudWatch Logs.

| compute cost | request cost | total Lambda cost |
| ---: | ---: | ---: |
| $6.04817946 | $0.00218580 | $6.05036526 |

### Cloud Trail latency ms (excluded cold start)

| min\(cloud\_trail\_latency\_ms\) | avg\(cloud\_trail\_latency\_ms\) | max\(cloud\_trail\_latency\_ms\) |
| :--- | :--- | :--- |
| 2683 | 708316.3260 | 1716316 |

### RDS Metrics

![img.png](rds/10M/img.png)

![img_1.png](rds/10M/img_1.png)

![img_2.png](rds/10M/img_2.png)