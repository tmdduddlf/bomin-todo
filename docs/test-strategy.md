# Test Strategy (Draft)

## Levels
- Unit: strategy math, avg price, target price.
- Integration: broker sandbox order flow.
- E2E: daily schedule to portfolio update.

## Environments
- Dev: local H2 and mock broker.
- Staging: paper trading broker.
- Prod: live broker with limited capital.

## Automation
- Nightly regression on staging.
- Synthetic failure injection (API timeout, price lag).

