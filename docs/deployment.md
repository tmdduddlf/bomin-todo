# Deployment Plan (Draft)

## Environments
- Dev: local
- Staging: paper trading
- Prod: live trading

## Release Steps
1) CI build + unit tests
2) Deploy to staging
3) Paper trading burn-in period
4) Enable prod with limited capital

## Rollback
- Disable strategy execution
- Revert to previous release
- Preserve data and logs

