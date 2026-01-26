-- V4__add_insights.sql
-- Add market insights for companies

INSERT INTO trade_insights (company_id, insight_type, content, priority, is_published, published_at, metadata) VALUES
(1, 'TECHNICAL', 'AAPL trading above 200-day moving average. Strong uptrend in place with support at $175. Consider buying dips.', 4, true, CURRENT_TIMESTAMP, '{"confidence": 0.85, "timeframe": "Daily", "indicator": "MA"}'),
(2, 'FUNDAMENTAL', 'MSFT Cloud division growing 25% YoY. Strong earnings guidance for next quarter. Valuation justified at current levels.', 5, true, CURRENT_TIMESTAMP, '{"confidence": 0.90, "timeframe": "Quarterly", "metric": "Revenue Growth"}'),
(3, 'TECHNICAL', 'GOOG RSI at 65, approaching overbought. Price near resistance at $145. Watch for consolidation or pullback.', 3, true, CURRENT_TIMESTAMP, '{"confidence": 0.75, "timeframe": "4H", "indicator": "RSI"}'),
(4, 'MOMENTUM', 'META showing early signs of reversal. Volume increasing on down days. Support at $300 being tested.', 2, true, CURRENT_TIMESTAMP, '{"confidence": 0.70, "timeframe": "Daily", "pattern": "Reversal"}'),
(5, 'TECHNICAL', 'NVDA in strong uptrend. MACD positive and trending up. Next target: $950 if $900 resistance breaks.', 5, true, CURRENT_TIMESTAMP, '{"confidence": 0.88, "timeframe": "Daily", "indicator": "MACD"}'),
(6, 'FUNDAMENTAL', 'JPM earnings beat expectations. Net interest margin improving due to higher rates. Dividend safe and likely to grow.', 4, true, CURRENT_TIMESTAMP, '{"confidence": 0.82, "timeframe": "Annual", "metric": "Earnings"}'),
(7, 'TECHNICAL', 'BAC price near support. Banking sector benefiting from higher interest rates. Risk/reward favorable at $38.', 3, true, CURRENT_TIMESTAMP, '{"confidence": 0.78, "timeframe": "Daily", "pattern": "Support"}'),
(8, 'TECHNICAL', 'JNJ consolidating between $155-162. Strong support at $150. Dividend provides downside protection.', 3, true, CURRENT_TIMESTAMP, '{"confidence": 0.80, "timeframe": "Weekly", "pattern": "Consolidation"}'),
(9, 'MOMENTUM', 'UNH showing strength after earnings. Healthcare sector benefiting from aging demographics. Long-term uptrend intact.', 4, true, CURRENT_TIMESTAMP, '{"confidence": 0.85, "timeframe": "Monthly", "sector": "Healthcare"}'),
(10, 'TECHNICAL', 'XOM crude oil correlation strong. OPEC production cuts supporting prices. Next resistance at $105.', 4, true, CURRENT_TIMESTAMP, '{"confidence": 0.82, "timeframe": "Daily", "correlation": "Oil"}'),
(11, 'FUNDAMENTAL', 'WMT resilient business model. Comparable store sales growing. E-commerce momentum accelerating. Strong buy.', 5, true, CURRENT_TIMESTAMP, '{"confidence": 0.88, "timeframe": "Quarterly", "metric": "CSA"}'),
(12, 'TECHNICAL', 'COST price making new highs. Volume confirming breakout. Member growth strong. Long-term buy and hold.', 4, true, CURRENT_TIMESTAMP, '{"confidence": 0.86, "timeframe": "Monthly", "pattern": "Breakout"}'),
(13, 'TECHNICAL', 'MCD RSI elevated but holding support. Franchise model resilient. Q3 earnings expected strong.', 3, true, CURRENT_TIMESTAMP, '{"confidence": 0.77, "timeframe": "Daily", "indicator": "RSI"}'),
(14, 'MOMENTUM', 'BA oversold after recent weakness. Defense spending increasing. Long-term outlook improving. Dip buyers emerging.', 3, true, CURRENT_TIMESTAMP, '{"confidence": 0.72, "timeframe": "Daily", "pattern": "Oversold"}'),
(15, 'TECHNICAL', 'CAT Relative Strength strong vs. S&P 500. Industrial cycle intact. Equipment demand robust. Support at $300.', 4, true, CURRENT_TIMESTAMP, '{"confidence": 0.81, "timeframe": "Daily", "relative_strength": "Strong"}');
