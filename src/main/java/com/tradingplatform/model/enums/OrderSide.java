package com.tradingplatform.model.enums;

public enum OrderSide {
    BUY("BUY", "Buy Order"),
    SELL("SELL", "Sell Order");

    private final String code;
    private final String description;

    OrderSide(String code, String description) {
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
