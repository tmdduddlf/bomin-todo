# Requirements (Draft)

## Goals
- Build a reliable, rules-based automation tool for executing the specified strategy.
- Provide clear, auditable reporting of orders, positions, and performance.

## In Scope
- Strategy execution engine (scheduler + rules).
- Broker integration (paper trading first, live later).
- Portfolio/position tracking and performance analytics.
- Web UI for monitoring, settings, and logs.
- Alerts and audit logging.

## Out of Scope
- Investment advice or personalized recommendations.
- Multi-broker aggregation in v1.
- Options/futures or non-ETF instruments.
- Complex ML-based prediction.

## Functional Requirements
- Strategy configuration: symbol, daily budget, split count, target profit rate.
- Daily buy workflow: 50% near avg price, 50% LOC order.
- Daily sell workflow: full position limit sell at avg price + target %.
- Order lifecycle management: place, amend, cancel, reconcile.
- Position and avg price tracking.
- Performance views: daily/weekly/monthly/total PnL and returns.
- Logging: order events, fill events, strategy actions, errors.
- Controls: start/stop, emergency stop.

## Non-Functional Requirements
- Reliability: daily execution success rate >= 99% (with retries and alerts).
- Latency: orders placed within 1 minute of trigger time.
- Security: encrypted secrets; least-privilege access.
- Observability: metrics, logs, and alerting.
- Testability: deterministic backtest and paper-trade simulations.

## Assumptions
- User supplies broker credentials and accepts broker terms.
- Market data access is available from broker or data provider.
- Trading hours and LOC order rules are broker-specific.

## Risks
- Broker API instability or throttling.
- Market data lag leading to stale avg price.
- Regulatory classification changes depending on jurisdiction.

