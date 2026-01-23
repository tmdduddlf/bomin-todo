# Data Model (Draft)

## Entities
- accounts: broker, status, created_at
- strategies: name, params_json, status, created_at
- orders: account_id, symbol, side, qty, price, type, status, created_at
- fills: order_id, qty, price, filled_at
- positions: account_id, symbol, avg_price, qty, updated_at
- portfolio_snapshots: account_id, equity, pnl, date
- logs: level, message, context_json, created_at

## Relationships
- accounts 1..N orders
- orders 1..N fills
- accounts 1..N positions
- accounts 1..N portfolio_snapshots

## Notes
- avg_price computed from fills.
- strategy params stored as JSON for versioning.

