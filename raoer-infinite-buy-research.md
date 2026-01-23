# Raoeor "Infinite Buy" Method (Research Notes)

Source summary based on a publicly accessible blog review:
- Title: "라오어의 미국주식 무한매수법 리뷰" (Tistory)
- URL: http://invest-trade.tistory.com/entry/라오어의-미국주식-무한매수법-리뷰
- Published: 2024-12-17

Access limitations:
- Namu Wiki page was blocked by CAPTCHA (403), so it could not be verified.
- DuckDuckGo search was used to discover sources; primary content came from the Tistory review above.

Key rules described in the review:
1) Target instruments
   - 3x leveraged ETFs (examples listed: TQQQ, SOXL, UPRO, etc.).

2) Capital allocation
   - Split principal into 40 equal parts.
   - Invest one part per day.

3) Buy execution (daily)
   - Use 50% of the daily amount near the current average price.
   - Use the remaining 50% as a market-on-close / LOC order.

4) Sell execution (daily)
   - Place a limit sell for the full position at +10% above the average buy price.
   - If the price hits the target, the position is fully sold for profit.

5) When principal is exhausted
   - If the target profit is not reached after exhausting the 40 parts, keep the existing account as-is.
   - Start the same strategy in a new account; future profits are intended to offset prior drawdowns.

Notes/assumptions for implementation:
- Average price must be updated continuously to compute the +10% sell target.
- Daily cycle implies a fixed trading window (market open to close).
- The "new account" approach implies multi-account tracking or sub-ledger separation.

Disclaimer:
This note is a distilled summary of a single secondary source, not a full or official specification.
Please provide the authoritative ruleset (book excerpts or your own summary) if exact fidelity is required.
