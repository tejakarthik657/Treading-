-- V2__seed_algorithms.sql
-- Seed trading algorithms into the database

INSERT INTO trading_algorithms (name, description, category, win_rate, sharpe_ratio, max_drawdown, is_public, is_active) VALUES
('SMA Crossover Strategy', 'Simple Moving Average 20/50 crossover - BUY on golden cross, SELL on death cross', 'TREND_FOLLOWING', 52.5, 1.85, -12.5, true, true),
('RSI Strategy', 'Relative Strength Index - BUY when oversold (<30), SELL when overbought (>70)', 'MEAN_REVERSION', 48.3, 1.62, -15.0, true, true),
('MACD Strategy', 'MACD signal line crossovers for trend changes', 'MOMENTUM', 55.2, 1.95, -11.8, true, true),
('Bollinger Bands Strategy', 'Bollinger Bands mean reversion - BUY at lower band, SELL at upper band', 'MEAN_REVERSION', 51.8, 1.72, -13.2, true, true),
('Stochastic Oscillator', 'Stochastic K/D crossovers for momentum signals', 'MOMENTUM', 50.1, 1.58, -16.4, true, true),
('EMA Crossover Strategy', 'Exponential Moving Average 12/26 crossover', 'TREND_FOLLOWING', 53.4, 1.88, -12.0, true, true),
('ADX Trend Strategy', 'Average Directional Index for strong trend identification', 'TREND_FOLLOWING', 54.1, 1.92, -11.5, true, true),
('Support/Resistance Strategy', 'Price action at key support and resistance levels', 'SUPPORT_RESISTANCE', 52.0, 1.75, -13.8, true, true),
('Z-Score Mean Reversion', 'Statistical mean reversion using Z-scores', 'MEAN_REVERSION', 49.5, 1.65, -14.6, true, true),
('Parabolic SAR Strategy', 'Parabolic SAR for stop and reverse signals', 'TREND_FOLLOWING', 51.2, 1.70, -14.2, true, true),
('Moving Average Ribbon', 'Multiple moving averages for trend confirmation', 'TREND_FOLLOWING', 56.3, 2.05, -10.8, true, true),
('Volume Weighted', 'Volume analysis combined with price action', 'MOMENTUM', 50.8, 1.68, -15.1, true, true),
('VWAP Reversion', 'VWAP mean reversion strategy for intraday', 'MEAN_REVERSION', 52.7, 1.82, -12.9, true, true),
('Donchian Breakout', 'Donchian channel breakout strategy', 'BREAKOUT', 48.9, 1.55, -16.8, true, true),
('SuperTrend Strategy', 'ATR-based SuperTrend for trend trading', 'TREND_FOLLOWING', 55.8, 2.01, -11.2, true, true);
