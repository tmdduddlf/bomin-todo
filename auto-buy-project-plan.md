# Auto-Buy Program Project Plan (From Requirements to Deployment)

This document outlines a full development lifecycle for an automated buying program
based on the "infinite buy" rules previously researched. It is structured for PM,
PL, and delivery teams, with clear phases, deliverables, and task allocation.

---
## 1) Goals and Scope

### 1.1 Business Goal
- Build a system that automatically executes the strategy for 3x leveraged ETFs
  (e.g., TQQQ, SOXL) and provides performance dashboards.

### 1.2 Scope In
- Strategy engine with rule-driven order placement.
- Broker integration (live or paper).
- Portfolio/position tracking and performance analytics.
- Web UI for monitoring and reporting.
- Alerts and audit logging.

### 1.3 Scope Out (Phase 1)
- Cross-broker aggregation (multiple brokers at once).
- Options/futures or non-ETF instruments.
- Complex AI forecasting.

### 1.4 Assumptions
- Market data access is available (broker or market data API).
- Sufficient capital to follow 40-split rule.
- Regulatory and compliance requirements are met by the user.

---
## 2) Roles and Responsibilities

### 2.1 PM (Project Manager)
- Owns requirements, milestones, schedule, scope.
- Coordinates QA and release readiness.

### 2.2 PL (Tech Lead)
- Owns architecture, tech choices, code standards.
- Reviews strategy implementation, performance, and reliability.

### 2.3 Backend Engineer
- Order management, strategy logic, data ingestion, APIs.

### 2.4 Frontend Engineer
- Dashboards, settings, logs, performance UI.

### 2.5 QA Engineer
- Test plans (unit/integration), backtests, release checklists.

### 2.6 DevOps Engineer
- CI/CD, infrastructure, secrets management, monitoring.

---
## 3) Requirements (Functional)

### 3.1 Strategy Execution
- 40-part capital split with daily 1-part investment.
- Daily buy:
  - 50% at/near current avg price.
  - 50% using market-on-close (LOC).
- Daily sell:
  - Limit sell at +10% above avg price for entire position.
- Tracking of avg price and remaining capital.

### 3.2 Order Management
- Create, update, cancel orders.
- Reconcile filled/unfilled orders.
- Retry and error handling for broker API failures.

### 3.3 Position and Portfolio
- Real-time position summary.
- Average buy price calculation.
- PnL (realized/unrealized), returns by day/week/month/total.

### 3.4 User Interface
- Strategy controls (start/stop, symbols, daily budget).
- Execution logs and alerts.
- Portfolio overview and performance charts.

### 3.5 Audit & Compliance
- Full order/price history.
- Strategy parameter versioning.
- Event logs for failures and manual overrides.

---
## 4) Non-Functional Requirements

- Reliability: 99% daily execution success (with retries).
- Latency: order placement within 1 minute of trigger.
- Security: API keys stored in a secrets manager.
- Observability: metrics, logs, alerting.
- Backtest capability for verification.

---
## 5) High-Level Architecture

### 5.1 Components
- Strategy Engine (Scheduler + Rules)
- Order Manager (Broker API)
- Market Data Service
- Portfolio Service
- Web API (REST)
- Web UI (dashboard)
- Database (positions, orders, logs)

### 5.2 Data Flow
1) Scheduler triggers daily cycle.
2) Strategy engine computes buy/sell targets.
3) Order manager places orders.
4) Broker fills are reconciled.
5) Portfolio recalculated and stored.
6) UI reads data through API.

---
## 6) Data Model (Initial Draft)

- accounts
  - id, broker, status, created_at
- strategies
  - id, name, params_json, status, created_at
- orders
  - id, account_id, symbol, side, qty, price, type, status, created_at
- fills
  - id, order_id, qty, price, filled_at
- positions
  - id, account_id, symbol, avg_price, qty, updated_at
- portfolio_snapshots
  - id, account_id, equity, pnl, date
- logs
  - id, level, message, context_json, created_at

---
## 7) API Contract (Initial Draft)

- POST /api/strategy/start
- POST /api/strategy/stop
- GET /api/portfolio
- GET /api/orders
- GET /api/logs
- GET /api/performance

---
## 8) Delivery Phases

### Phase 0: Discovery and Validation
- Confirm exact strategy rules.
- Identify broker API (paper or live).
- Identify market data source.
- Define constraints and compliance considerations.
Deliverable: Final requirements doc.

### Phase 1: MVP (Paper Trading)
- Implement strategy engine with paper broker.
- Basic UI: logs, portfolio snapshot, PnL.
- Basic analytics: daily/weekly returns.
Deliverable: MVP demo.

### Phase 2: Live Trading
- Secure broker integration.
- Risk controls: max daily spend, emergency stop.
- Full audit logs and alerts.
Deliverable: Production-ready release.

### Phase 3: Optimization
- Backtesting, metrics, and performance tuning.
- Multi-symbol strategy support.
Deliverable: v2 roadmap and feature set.

---
## 9) Task Breakdown by Role

### PM Tasks
- Requirements and scope, stakeholder alignment.
- Plan milestones and release checklists.
- Define success metrics.

### PL Tasks
- Architecture and tech stack selection.
- Define coding standards and review process.
- Design strategy engine rules and data flow.

### Backend Tasks
- Implement API layer and database schema.
- Implement strategy engine and scheduler.
- Implement broker integration, orders, reconciliation.
- Implement portfolio calculations and performance metrics.

### Frontend Tasks
- UI for strategy controls and monitoring.
- Dashboard charts (PnL, equity curve).
- Logs and order history views.

### QA Tasks
- Unit and integration tests.
- Simulated order flow tests.
- Regression test plan and release criteria.

### DevOps Tasks
- CI/CD pipeline.
- Secrets management.
- Monitoring and alerting.
- Deployment plan and rollback.

---
## 10) Risks and Mitigations

- Broker API instability -> retry logic, fallback alerts.
- Strategy fidelity errors -> automated backtests and cross-checks.
- Market data lag -> source redundancy, caching.
- Compliance issues -> user responsibility, clear disclaimers.

---
## 11) Testing Strategy

- Unit tests: strategy logic, avg price math.
- Integration tests: order lifecycle with broker sandbox.
- E2E tests: daily schedule to portfolio update.
- Backtest validation: compare expected vs actual.

---
## 12) Deployment Plan

### 12.1 Environments
- Dev -> Staging -> Prod

### 12.2 Release Steps
1) Validate build and tests in staging.
2) Run paper trading for X days.
3) Enable live trading with limited capital.
4) Monitor and scale.

---
## 13) Open Questions

- Confirm exact "infinite buy" rules (variants exist).
- Which broker and market data source?
- Paper trading or live from day one?
- Required performance metrics for dashboard?

---
## 14) Next Actions

1) Validate strategy rules with authoritative source.
2) Choose broker + data source.
3) Approve MVP scope and timeline.
