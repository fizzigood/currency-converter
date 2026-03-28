package com.wigell.currencyconverter.exception;

// Används när käll- och målvalutor inte matchar.
public class CurrencyMismatchException extends IllegalArgumentException {

    private final String from;
    private final String to;

    public CurrencyMismatchException(String from, String to) {
        super(from + " och " + to);
        this.from = from;
        this.to = to;
    }

    public String getFrom() { return from; }
    public String getTo() { return to; }
}

