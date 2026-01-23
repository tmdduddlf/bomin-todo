# API Spec (Draft)

## Endpoints
- POST /api/strategy/start
- POST /api/strategy/stop
- GET /api/strategy/status
- GET /api/portfolio
- GET /api/orders
- GET /api/fills
- GET /api/positions
- GET /api/performance
- GET /api/logs

## Auth
- API key or session-based auth (TBD).

## Error Model
- 400: validation error
- 401: unauthorized
- 404: not found
- 409: conflict (e.g., strategy already running)
- 500: internal error

