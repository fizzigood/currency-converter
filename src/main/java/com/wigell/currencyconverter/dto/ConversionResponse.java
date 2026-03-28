package com.wigell.currencyconverter.dto;

import com.wigell.currencyconverter.model.Money;

// Den här klassen används som svar på en valutakonverteringsförfrågan,
// innehåller både den ursprungliga summan (from) och den konverterade summan (to).
public record ConversionResponse(Money from, Money to) { }
