| function\_name | configured\_memory\_mb | count\(function\_name\) | min\(runtime\) | avg\(runtime\) | max\(runtime\) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| s3-cloud-trail-event-control-flow-dispatcher | 1769 | 1 | 132738 | 132738.0000 | 132738 |
| s3-cloud-trail-event-control-flow-loader | 640 | 3000 | 772 | 8041.6453 | 27237 |
| s3-cloud-trail-event-control-flow-processor | 640 | 30 | 29737 | 36156.0333 | 39177 |
| s3-cloud-trail-event-control-flow-query | 1024 | 1 | 14432 | 14432.0000 | 14432 |


##### Total pipeline execution time: 256279ms

### Estimated Lambda cost (USD)

Estimate uses configured memory, recorded average runtime, x86_64 in us-east-2, and on-demand rates of $0.0000166667 per GB-second plus $0.20 per million requests. It excludes free tier, discounts, and non-Lambda charges such as S3, RDS, and CloudWatch Logs.

| compute cost | request cost | total Lambda cost |
| ---: | ---: | ---: |
| $0.26666308 | $0.00060640 | $0.26726948 |

### Cloud Trail latency ms (excluded cold start)

| min\(cloud\_trail\_latency\_ms\) | avg\(cloud\_trail\_latency\_ms\) | max\(cloud\_trail\_latency\_ms\) |
| :--- | :--- | :--- |
| 2683 | 380124.8166 | 644729 |

### RDS Metrics

![img.png](rds/3M/img.png)

![img_1.png](rds/3M/img_1.png)

![img_2.png](rds/3M/img_2.png)