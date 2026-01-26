package com.tradingplatform.algorithm.indicators;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class TechnicalIndicators {
    
    // Simple Moving Average
    public static BigDecimal sma(List<BigDecimal> prices, int period) {
        if (prices.size() < period) return BigDecimal.ZERO;
        return prices.subList(prices.size() - period, prices.size())
            .stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(new BigDecimal(period), 4, RoundingMode.HALF_UP);
    }
    
    // Exponential Moving Average
    public static BigDecimal ema(List<BigDecimal> prices, int period) {
        if (prices.size() < period) return sma(prices, Math.min(period, prices.size()));
        BigDecimal multiplier = new BigDecimal(2).divide(new BigDecimal(period + 1), 8, RoundingMode.HALF_UP);
        BigDecimal ema = sma(prices.subList(0, period), period);
        for (int i = period; i < prices.size(); i++) {
            ema = prices.get(i).multiply(multiplier).add(ema.multiply(BigDecimal.ONE.subtract(multiplier)));
        }
        return ema;
    }
    
    // RSI (Relative Strength Index)
    public static BigDecimal rsi(List<BigDecimal> prices, int period) {
        if (prices.size() < period + 1) return BigDecimal.ZERO;
        
        BigDecimal gains = BigDecimal.ZERO;
        BigDecimal losses = BigDecimal.ZERO;
        
        for (int i = prices.size() - period; i < prices.size(); i++) {
            BigDecimal change = prices.get(i).subtract(prices.get(i - 1));
            if (change.signum() > 0) gains = gains.add(change);
            else losses = losses.add(change.abs());
        }
        
        BigDecimal avgGain = gains.divide(new BigDecimal(period), 8, RoundingMode.HALF_UP);
        BigDecimal avgLoss = losses.divide(new BigDecimal(period), 8, RoundingMode.HALF_UP);
        
        if (avgLoss.signum() == 0) return new BigDecimal(100);
        BigDecimal rs = avgGain.divide(avgLoss, 8, RoundingMode.HALF_UP);
        return new BigDecimal(100).subtract(new BigDecimal(100).divide(BigDecimal.ONE.add(rs), 2, RoundingMode.HALF_UP));
    }
    
    // MACD (Moving Average Convergence Divergence)
    public static BigDecimal macd(List<BigDecimal> prices) {
        BigDecimal ema12 = ema(prices, 12);
        BigDecimal ema26 = ema(prices, 26);
        return ema12.subtract(ema26);
    }
    
    // Bollinger Bands Upper
    public static BigDecimal bbUpper(List<BigDecimal> prices, int period, BigDecimal stdDev) {
        return sma(prices, period).add(stdDev.multiply(standardDeviation(prices, period)));
    }
    
    // Bollinger Bands Lower
    public static BigDecimal bbLower(List<BigDecimal> prices, int period, BigDecimal stdDev) {
        return sma(prices, period).subtract(stdDev.multiply(standardDeviation(prices, period)));
    }
    
    // Standard Deviation
    public static BigDecimal standardDeviation(List<BigDecimal> prices, int period) {
        if (prices.size() < period) return BigDecimal.ZERO;
        List<BigDecimal> subset = prices.subList(prices.size() - period, prices.size());
        BigDecimal mean = subset.stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(new BigDecimal(period), 8, RoundingMode.HALF_UP);
        BigDecimal variance = subset.stream()
            .map(p -> p.subtract(mean).pow(2))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(new BigDecimal(period), 8, RoundingMode.HALF_UP);
        return new BigDecimal(Math.sqrt(variance.doubleValue()));
    }
    
    // ATR (Average True Range)
    public static BigDecimal atr(List<BigDecimal> highs, List<BigDecimal> lows, List<BigDecimal> closes, int period) {
        if (highs.size() < 2) return BigDecimal.ZERO;
        List<BigDecimal> trueRanges = new ArrayList<>();
        for (int i = 1; i < highs.size(); i++) {
            BigDecimal tr1 = highs.get(i).subtract(lows.get(i));
            BigDecimal tr2 = highs.get(i).subtract(closes.get(i - 1)).abs();
            BigDecimal tr3 = lows.get(i).subtract(closes.get(i - 1)).abs();
            trueRanges.add(tr1.max(tr2).max(tr3));
        }
        return ema(trueRanges, period);
    }
    
    // Stochastic Oscillator
    public static BigDecimal stochastic(List<BigDecimal> prices, int period) {
        if (prices.size() < period) return BigDecimal.ZERO;
        List<BigDecimal> subset = prices.subList(prices.size() - period, prices.size());
        BigDecimal lowest = subset.stream().reduce(BigDecimal::min).orElse(BigDecimal.ZERO);
        BigDecimal highest = subset.stream().reduce(BigDecimal::max).orElse(BigDecimal.ONE);
        BigDecimal current = prices.get(prices.size() - 1);
        return current.subtract(lowest).divide(highest.subtract(lowest), 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
    }
    
    // CCI (Commodity Channel Index)
    public static BigDecimal cci(List<BigDecimal> prices, int period) {
        if (prices.size() < period) return BigDecimal.ZERO;
        BigDecimal typicalPrice = prices.get(prices.size() - 1);
        BigDecimal smaValue = sma(prices, period);
        BigDecimal devAmount = meanDeviation(prices, period);
        if (devAmount.signum() == 0) return BigDecimal.ZERO;
        return typicalPrice.subtract(smaValue).divide(devAmount.multiply(new BigDecimal("0.015")), 4, RoundingMode.HALF_UP);
    }
    
    // Mean Deviation
    public static BigDecimal meanDeviation(List<BigDecimal> prices, int period) {
        if (prices.size() < period) return BigDecimal.ZERO;
        List<BigDecimal> subset = prices.subList(prices.size() - period, prices.size());
        BigDecimal mean = subset.stream().reduce(BigDecimal.ZERO, BigDecimal::add).divide(new BigDecimal(period), 8, RoundingMode.HALF_UP);
        return subset.stream()
            .map(p -> p.subtract(mean).abs())
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(new BigDecimal(period), 8, RoundingMode.HALF_UP);
    }
    
    // ADX (Average Directional Index)
    public static BigDecimal adx(List<BigDecimal> highs, List<BigDecimal> lows, int period) {
        if (highs.size() < period + 1) return BigDecimal.ZERO;
        BigDecimal plusDM = BigDecimal.ZERO;
        BigDecimal minusDM = BigDecimal.ZERO;
        
        for (int i = highs.size() - period; i < highs.size(); i++) {
            BigDecimal upMove = highs.get(i).subtract(highs.get(i - 1));
            BigDecimal downMove = lows.get(i - 1).subtract(lows.get(i));
            if (upMove.signum() > 0 && upMove.compareTo(downMove) > 0) plusDM = plusDM.add(upMove);
            if (downMove.signum() > 0 && downMove.compareTo(upMove) > 0) minusDM = minusDM.add(downMove);
        }
        
        BigDecimal di = plusDM.subtract(minusDM).abs().divide(plusDM.add(minusDM), 4, RoundingMode.HALF_UP);
        return di.multiply(new BigDecimal(100));
    }
    
    // Rate of Change
    public static BigDecimal roc(List<BigDecimal> prices, int period) {
        if (prices.size() < period + 1) return BigDecimal.ZERO;
        BigDecimal current = prices.get(prices.size() - 1);
        BigDecimal previous = prices.get(prices.size() - period - 1);
        return current.subtract(previous).divide(previous, 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
    }
    
    // VWAP (Volume Weighted Average Price)
    public static BigDecimal vwap(List<BigDecimal> prices, List<Long> volumes) {
        if (prices.size() != volumes.size() || prices.isEmpty()) return BigDecimal.ZERO;
        BigDecimal numerator = BigDecimal.ZERO;
        BigDecimal denominator = BigDecimal.ZERO;
        for (int i = 0; i < prices.size(); i++) {
            numerator = numerator.add(prices.get(i).multiply(new BigDecimal(volumes.get(i))));
            denominator = denominator.add(new BigDecimal(volumes.get(i)));
        }
        if (denominator.signum() == 0) return BigDecimal.ZERO;
        return numerator.divide(denominator, 4, RoundingMode.HALF_UP);
    }
    
    // OBV (On Balance Volume)
    public static Long obv(List<BigDecimal> prices, List<Long> volumes) {
        if (prices.size() < 2 || prices.size() != volumes.size()) return 0L;
        long obv = volumes.get(0);
        for (int i = 1; i < prices.size(); i++) {
            if (prices.get(i).compareTo(prices.get(i - 1)) > 0) obv += volumes.get(i);
            else if (prices.get(i).compareTo(prices.get(i - 1)) < 0) obv -= volumes.get(i);
        }
        return obv;
    }
}
