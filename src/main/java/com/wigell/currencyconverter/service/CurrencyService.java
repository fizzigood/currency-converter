package com.wigell.currencyconverter.service;

import com.wigell.currencyconverter.exception.CurrencyApiException;
import com.wigell.currencyconverter.exception.UnsupportedCurrencyException;
import com.wigell.currencyconverter.model.Money;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

// Servicelagret som hanterar valutakonvertering enligt inhämtade växelkurser.
// "Fabriken" — gör själva jobbet, hämtar växelkurser och utför konverteringar.
// Genom att använda en cache för växelkurser minskar vi antalet anrop till det externa API:et och förbättrar prestandan.
// Valutakurserna uppdateras var 10:e minut för att hålla dem relativt aktuella utan att överbelasta API:et.
@Service
public class CurrencyService {

    private final RestTemplate restTemplate;

    // Validerar att valutakoden stöds (om inte kastas UnsupportedCurrencyException)
    private static final Set<String> SUPPORTED_CURRENCIES = Set.of(
            "SEK", "USD", "EUR", "DKK", "THB", "GBP", "PLN", "NOK", "JPY"
    );

    // Frankfurter API uppdateras en gång per dag, så det vore slöseri att anropa det varje gång.
    // ConcurrentHashMap gör den trådsäker, så att den fungerar även om flera anrop kommer samtidigt.
    private final Map<String, BigDecimal> rateCache = new ConcurrentHashMap<>();
    private static final long CACHE_TTL_MS = 10 * 60 * 1000;
    private volatile long lastFetchTime = 0;

    public CurrencyService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Set<String> getSupportedCurrencies() {
        return SUPPORTED_CURRENCIES;
    }

    public Money convert(Money amount, String toCurrencyCode) {
        toCurrencyCode = toCurrencyCode.trim().toUpperCase();

        validateCurrency(amount.getCurrency().getCurrencyCode());
        validateCurrency(toCurrencyCode);

        if (amount.getCurrency().getCurrencyCode().equals(toCurrencyCode)) {
            return amount;
        }

        BigDecimal rate = getRate(amount.getCurrency().getCurrencyCode(), toCurrencyCode);
        BigDecimal convertedAmount = amount.getAmount().multiply(rate);

        return new Money(convertedAmount, Currency.getInstance(toCurrencyCode));
    }

    public Map<String, Money> convertToAll(Money amount, Set<String> targetCurrencies) {
        return targetCurrencies.stream()
                .map(String::toUpperCase)
                .filter(SUPPORTED_CURRENCIES::contains)
                .collect(Collectors.toMap(
                        currency -> currency,
                        currency -> convert(amount, currency)
                ));
    }

    private void validateCurrency(String currency) {
        if (!SUPPORTED_CURRENCIES.contains(currency)) {
            throw new UnsupportedCurrencyException(currency);
        }
    }

    private BigDecimal getRate(String from, String to) {
        long now = System.currentTimeMillis();
        String key = from + "_" + to;

        if (now - lastFetchTime > CACHE_TTL_MS || !rateCache.containsKey(key)) {
            fetchRates(from, to);
            lastFetchTime = now;
        }

        return rateCache.get(key);
    }

    private void fetchRates(String from, String to) {
        String url = "https://api.frankfurter.app/latest?from=" + from + "&to=" + to;
        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        if (response == null || !response.containsKey("rates")) {
            throw new CurrencyApiException();
        }

        @SuppressWarnings("unchecked")
        Map<String, Double> rates = (Map<String, Double>) response.get("rates");
        rates.forEach((currency, rate) -> rateCache.put(from + "_" + currency, BigDecimal.valueOf(rate)));
    }
}