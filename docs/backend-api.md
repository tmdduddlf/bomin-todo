# Backend API Details (Draft)

## Request/Response Examples

### POST /api/strategy/start
Request:
{
  "symbol": "TQQQ",
  "splitCount": 40,
  "dailyAmount": 100,
  "targetProfitPct": 10
}
Response:
{
  "status": "running"
}

### GET /api/portfolio
Response:
{
  "equity": 10000,
  "pnl": 250,
  "returnPct": 2.5
}

## Validation Rules
- splitCount must be > 0
- dailyAmount must be > 0
- targetProfitPct must be > 0

## Error Codes
- STRATEGY_ALREADY_RUNNING
- INVALID_PARAMS
- BROKER_ERROR

