package com.wigell.currencyconverter.controller;

import com.wigell.currencyconverter.dto.ConversionResponse;
import com.wigell.currencyconverter.model.Money;
import com.wigell.currencyconverter.service.CurrencyService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Set;

// Controller-lagret som hanterar HTTP-förfrågningar för valutakonvertering.
// Den tar emot parametrar, validerar dem och anropar CurrencyService för att utföra konverteringen.
// Resultatet returneras i ett standardiserat format.
// "Receptionen" — tar emot förfrågan, "validerar" den och "dirigerar" den vidare till service-lagret.
@RestController
@RequestMapping("/api/v1/currency")
public class CurrencyController {

    private final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService) {
        this.currencyService = currencyService;
    }

    @GetMapping("/convert")
    public Object convert(
            @RequestParam BigDecimal amount,
            @RequestParam String from,
            @RequestParam(required = false) String to) {

        Money fromMoney = Money.of(amount, from.trim());

        Set<String> targetCurrencies = (to == null || to.isBlank())
                ? currencyService.getSupportedCurrencies()
                : Set.of(to.trim().toUpperCase().split("\\s*,\\s*"));

        if (targetCurrencies.size() == 1) {
            String toCurrency = targetCurrencies.iterator().next();
            Money toMoney = currencyService.convert(fromMoney, toCurrency);
            return new ConversionResponse(fromMoney, toMoney);
        }

        return currencyService.convertToAll(fromMoney, targetCurrencies);
    }
}