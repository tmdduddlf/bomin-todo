# System Architecture (Draft)

## Overview
A service that schedules daily strategy executions, places broker orders, reconciles fills,
updates positions/portfolio metrics, and exposes an API for a web dashboard.

## Components
- Scheduler: triggers daily buy/sell flows.
- Strategy Engine: computes order targets from current avg price and rules.
- Order Manager: broker API integration + retries.
- Market Data: price snapshots for avg price and decision points.
- Portfolio Service: positions, PnL, performance snapshots.
- API Gateway: REST endpoints for UI.
- Database: orders, fills, positions, logs.

## Data Flow
1) Scheduler starts daily cycle.
2) Strategy Engine calculates buy/sell orders.
3) Order Manager sends orders to broker.
4) Fills are reconciled into positions.
5) Portfolio metrics and snapshots are stored.
6) UI reads data via API.

## Tech Stack (Proposed)
- Backend: Java 17, Spring Boot, MyBatis, H2 for dev, Postgres for prod.
- Frontend: Vite + Vue 3.
- Scheduler: Spring Scheduler or Quartz.
- Observability: Prometheus + Grafana (or equivalent).

