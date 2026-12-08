| function\_name | configured\_memory\_mb | count\(function\_name\) | min\(runtime\) | avg\(runtime\) | max\(runtime\) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| s3-cloud-trail-event-control-flow-dispatcher | 1769 | 1 | 109222 | 109222.0000 | 109222 |
| s3-cloud-trail-event-control-flow-loader | 640 | 5000 | 721 | 22160.4180 | 207770 |
| s3-cloud-trail-event-control-flow-processor | 640 | 50 | 27688 | 36415.5800 | 40547 |
| s3-cloud-trail-event-control-flow-query | 1024 | 1 | 25339 | 25339.0000 | 25339 |

##### Total pipeline execution time: 760573ms

### Estimated Lambda cost (USD)

Estimate uses configured memory, recorded average runtime, x86_64 in us-east-2, and on-demand rates of $0.0000166667 per GB-second plus $0.20 per million requests. It excludes free tier, discounts, and non-Lambda charges such as S3, RDS, and CloudWatch Logs.

| compute cost | request cost | total Lambda cost |
| ---: | ---: | ---: |
| $1.17672431 | $0.00101040 | $1.17773471 |

### Cloud Trail latency ms (excluded cold start)

| min\(cloud\_trail\_latency\_ms\) | avg\(cloud\_trail\_latency\_ms\) | max\(cloud\_trail\_latency\_ms\) |
| :--- | :--- | :--- |
| 2676 | 269912.2429 | 608422 |

### RDS Metrics

![img.png](rds/5M/img.png)

![img_1.png](rds/5M/img_1.png)

![img_2.png](rds/5M/img_2.png)