# MVP Plan (Draft)

## Milestones
1) Requirements lock + broker/data selection
2) Paper trading engine + UI monitoring
3) Backtest report + reliability checks
4) MVP demo and stakeholder sign-off

## Timeline (Example, 6-8 weeks)
- Week 1-2: Requirements, architecture, broker sandbox setup
- Week 3-4: Strategy engine + order flow + storage
- Week 5: UI dashboards + logs
- Week 6: Paper trading + test hardening
- Week 7-8: Buffer and MVP demo

## Dependencies
- Broker sandbox/paper API access
- Market data access (real-time or delayed)
- Final strategy rules specification

## Acceptance Criteria
- Daily cycle runs end-to-end without manual intervention for 10 consecutive days.
- Orders and fills reconcile to positions with no mismatches.
- UI shows correct PnL and order history.
- All critical alerts fire on simulated failures.

