package com.tradingplatform.model.enums;

public enum SignalType {
    BUY("BUY", "Buy Signal - Strong buy signal"),
    STRONG_BUY("STRONG_BUY", "Strong Buy Signal"),
    SELL("SELL", "Sell Signal"),
    STRONG_SELL("STRONG_SELL", "Strong Sell Signal"),
    HOLD("HOLD", "Hold Signal"),
    NEUTRAL("NEUTRAL", "Neutral Signal");

    private final String code;
    private final String description;

    SignalType(String code, String description) {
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
