package com.tradingplatform.model.enums;

public enum AlgorithmCategory {
    MOMENTUM("MOMENTUM", "Momentum-based trading strategies"),
    MEAN_REVERSION("MEAN_REVERSION", "Mean reversion strategies"),
    TREND_FOLLOWING("TREND_FOLLOWING", "Trend following strategies"),
    MEAN_REVERSION_VOLATILITY("MEAN_REVERSION_VOLATILITY", "Mean reversion with volatility"),
    VOLUME_BASED("VOLUME_BASED", "Volume-based strategies"),
    SUPPORT_RESISTANCE("SUPPORT_RESISTANCE", "Support and resistance strategies"),
    TECHNICAL_ANALYSIS("TECHNICAL_ANALYSIS", "Technical analysis strategies"),
    MACHINE_LEARNING("MACHINE_LEARNING", "Machine learning strategies"),
    ARBITRAGE("ARBITRAGE", "Arbitrage strategies"),
    CUSTOM("CUSTOM", "Custom user strategies");

    private final String code;
    private final String description;

    AlgorithmCategory(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
