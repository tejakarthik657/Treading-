package com.tradingplatform.model.enums;

public enum Timeframe {
    ONE_MIN("1m"), FIVE_MIN("5m"), FIFTEEN_MIN("15m"),
    THIRTY_MIN("30m"), ONE_HOUR("1h"), FOUR_HOUR("4h"),
    ONE_DAY("1d"), ONE_WEEK("1w"), ONE_MONTH("1M");
    
    private final String value;
    
    Timeframe(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
}
