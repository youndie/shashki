---
id: B-104
title: "Run kaputt over the receipt claim and the ride history with Postgres and the broker, and pin what survives"
status: open
priority: P3
size: S
stage: stage-6-what-running-it-said
---

# B-104 — kaputt over the server fixes needs Postgres and the broker

`server`, `auth-client` and `crash-client` now apply sborka's mutation convention: kaputt, with its
version pinned by sborka (youndie/kaputt#5). Nothing is instrumented until `mutationTest` is named.

The first run replayed four server fixes on the JVM target: #25 (`d65fdcf`), #27 (`3168024`),
#48 (`4f9aa31`) and #49 (`b3da98f`). With no Docker on the machine, the tests were narrowed to the 17
classes that need neither Postgres, the broker nor Mailpit.

```bash
./gradlew --no-configuration-cache :server:mutationTest -Pmutation.since=d65fdcf~1 -Pmutation.tests=<those 17 classes>
```

Result: 114 mutants, 30 killed, 84 survived, 65 never executed, 54 s.

| fix | killed | survived |
|---|---|---|
| #25 | 0 | 28 |
| #27 | 0 | 2 |
| #48 | 0 | 20 |
| #49 | 2 | 0 |

The first attempt did not get that far. Its baseline failed on the two Mailpit tests behind
`assumeTrue`, because kaputt counted an aborted test as a failure. That is fixed in
youndie/kaputt#22 and taken through sborka 0.5.0.155.

## What a run with Postgres and the broker has to look at

Most survivors are lines only a database or a broker reaches. Without those this run is not a
verdict on them.

- **#25, the receipt claim.** Neither the `ExposedReceiptClaims` table and its `claim` nor the
  `!claims.claim(...)` branch in `SettlementSteps` ran. The settlement tests that exercise them sit
  on `PostgresHarness`.
- **#48, the ride history across a broker restart.** No line of `BooblikRideHistory`'s
  re-subscription ran: the follow, the restart, the out-of-range offset.

Two survivors did run:
- `STUCK_AFTER = 90.seconds` (#27): `91` and `89` survive. The sweeper's tests use their own
  thresholds, so the production value is free. This is not a hole, unless the 90 s is a decision a
  test should pin.
- `SettlementSteps.kt:478`: removing the call that sets tracing survives. No test reads the
  settlement's tracing.

- AC: the same command without `-Pmutation.tests`, with the compose stack up (CI, or the box). The
  claim and re-subscription mutants are killed, or named here.
- Anchors: `server/src/main/kotlin/io/github/youndie/shashki/server/feature/receipt/data/ExposedReceiptClaims.kt`,
  `server/src/main/kotlin/io/github/youndie/shashki/server/feature/events/data/BooblikRideHistory.kt`,
  `server/src/main/kotlin/io/github/youndie/shashki/server/feature/settlement/saga/SettlementSteps.kt`.
