# Test Cases (Draft)

## Strategy Logic
- Split count divides total capital into equal parts.
- Daily amount uses correct split part.
- Sell target = avg_price * (1 + target%).

## Order Lifecycle
- Place buy order -> fill -> position update.
- Place sell order -> fill -> position close.
- Cancel unfilled orders on schedule.

## UI/UX
- Strategy start/stop toggles reflect backend status.
- Logs update when new orders arrive.
- Performance chart updates daily.

