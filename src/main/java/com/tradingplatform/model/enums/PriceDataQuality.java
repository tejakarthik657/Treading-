package com.tradingplatform.model.enums;

/**
 * Price data quality enumeration tracking data source and freshness
 */
public enum PriceDataQuality {
    REAL_TIME("Real-time data (< 1 second delay)"),
    DELAYED_15MIN("15-minute delayed data"),
    EOD("End of day data"),
    SIMULATED("Simulated/backtesting data");
    
    private final String description;
    
    PriceDataQuality(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public boolean isRealTime() {
        return this == REAL_TIME;
    }
}
