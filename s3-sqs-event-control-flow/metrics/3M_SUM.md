| function\_name | configured\_memory\_mb | count\(function\_name\) | min\(runtime\) | avg\(runtime\) | max\(runtime\) |
| :--- | ---: | ---: | ---: | ---: | ---: |
| s3-sqs-event-control-flow-dispatcher | 1769 | 1 | 129366 | 129366.0000 | 129366 |
| s3-sqs-event-control-flow-loader | 640 | 3001 | 538 | 9292.4618 | 42144 |
| s3-sqs-event-control-flow-processor | 640 | 30 | 36917 | 46178.0333 | 51879 |
| s3-sqs-event-control-flow-query | 1024 | 1 | 14806 | 14806.0000 | 14806 |

##### Total pipeline execution time: 260957ms

### Estimated Lambda cost (USD)

Estimate uses current configured memory, SAAF average runtime, x86\_64 in us-east-2, and on-demand rates of $0.0000166667 per GB-second plus $0.20 per million requests. It excludes free tier, discounts, and non-Lambda charges such as SQS, S3, RDS, and CloudWatch Logs.

| compute cost | request cost | total Lambda cost |
| ---: | ---: | ---: |
| $0.30888900 | $0.00060660 | $0.30949560 |

### SQS latency ms (exclude cold start)

| min\(sqs\_latency\_ms\) | avg\(sqs\_latency\_ms\) | max\(sqs\_latency\_ms\) |
| :--- | :--- | :--- |
| 52 | 95952.3124 | 231419 |

### RDS Metrics

![img.png](rds-metrics/3M/img_3.png)

![img.png](rds-metrics/3M/img_4.png)

![img.png](rds-metrics/3M/img_5.png)