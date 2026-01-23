# Backend Design (Draft)

## Domain Model
- StrategyConfig: symbol, split_count, daily_amount, target_profit_pct, enabled
- Order: side, type, price, qty, status
- Fill: qty, price, timestamp
- Position: symbol, qty, avg_price
- PortfolioSnapshot: equity, pnl, timestamp

## Services
- StrategyService: compute buy/sell orders
- OrderService: place/amend/cancel, reconciliation
- PositionService: update avg price and qty
- PerformanceService: aggregate returns
- LogService: event tracking

## Data Access
- MyBatis mappers for orders, fills, positions, snapshots, logs

## Scheduler/Strategy
- Daily job at market open: compute buy orders
- Daily job at market close: place LOC order
- Daily job for sell target update (avg price + target%)

