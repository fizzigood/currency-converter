package com.wigell.currencyconverter.exception;

// Används när användaren försöker konvertera en valuta som inte finns i systemet.
// Den innehåller en sträng som representerar den ogiltiga valutan som användaren försökte använda, och ett getter för att inhämta valuta.
public class UnsupportedCurrencyException extends IllegalArgumentException {

    private final String currency;

    public UnsupportedCurrencyException(String currency) {
        super(currency);
        this.currency = currency;
    }

    public String getCurrency() { return currency; }
}

