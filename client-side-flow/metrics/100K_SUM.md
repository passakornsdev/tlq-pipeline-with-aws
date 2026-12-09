| function_name | configured_memory_mb | count(function_name) | min(measured_ms) | avg(measured_ms) | max(measured_ms) |
| :--- | ---: | ---: | ---: | ---: | ---: |
| Transform | 1769 | 500 | 21.541294 | 25.286437 | 119.639051 |
| Load | 640 | 500 | 349.840888 | 416.760155 | 5493.937894 |
| Query | 1024 | 3 | 371.425168 | 1267.209493 | 2985.724949 |

Transform, Load, and Query values are custom handler-processing measurements, not SAAF runtime or Lambda billed duration. Prepare timing is omitted from this table.

##### Total pipeline execution time: 2767911.917ms

This is `roundPreparationThroughFinalQueryElapsedMs`: client preparation-start through final Query response validation, including readiness checks and authentication. The TLQ-only interval was 2750143.552 ms. The 100K round passed correctness checks: 99,998 records, USD 15,186,617.30 total, 1 overall group, 56 state groups, and 136 hospital groups.

### Estimated Lambda Cost (USD)

Compute cost is estimated from the reported average handler-processing durations, configured memory, and invocation counts for Transform, Load, and Query at the us-east-2 x86-64 on-demand rate of $0.0000166667 per GB-second. This excludes Prepare. The included functions made 1,003 Lambda requests; at $0.20 per million requests, request cost is $0.00020060. These handler-processing durations are a proxy, not Lambda billed duration, so this is not an actual billed-cost figure. Estimates exclude free tier, discounts, and credits.

| compute cost | request cost | total Lambda cost |
| --- | ---: | --- |
| $0.00259802 | $0.00020060 | $0.00279862 |

### Transform-to-Load handoff ms (custom timestamps)

| min(handoff_ms) | avg(handoff_ms) | max(handoff_ms) |
| ---: | ---: | ---: |
| 2383.000000 | 3216.050000 | 5586.000000 |

The 500 samples measure T2-T1: T1 is captured after Transform conversion immediately before response construction/return, and T2 at Load handler entry. This interval includes response transfer, client forwarding/signing, request transfer, and scheduling; it is not pure network latency. Cross-environment clock error was not measured, and negative values were preserved rather than clamped.

### RDS Metrics

No RDS time-series metrics or chart images are included in `MEMORY_100K_REPORT.md`. The recorded database configuration was MySQL Community 8.4.11 on `db.m7g.xlarge`, Single-AZ, with 20 GiB encrypted gp3 storage, 3000 IOPS, and 125 MiB/s throughput.