package com.example.claims.common;

/** The six markets, each with the currency its claims are paid in. */
public enum MarketEnum {
    SG("SGD"),
    MY("MYR"),
    TH("THB"),
    ID("IDR"),
    HK("HKD"),
    AU("AUD");

    private final String currency;

    MarketEnum(String currency) {
        this.currency = currency;
    }

    public String getCurrency() {
        return currency;
    }
}
