package com.wigell.currencyconverter.exception;

// Används för nätverksfel eller ogiltiga svar från valutakonverterings-API:et.
public class CurrencyApiException extends RuntimeException {

    public CurrencyApiException() {
        super();
    }
}

