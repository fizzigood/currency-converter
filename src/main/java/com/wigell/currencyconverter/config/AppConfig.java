package com.wigell.currencyconverter.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

// En RestTemplate-bean som kan användas för att göra HTTP-anrop till valutakonverterings-API:et.
// CurrencyService använder AppConfig för att hämta växelkurser och utföra konverteringar.
// Genom att definiera den som en @Bean kan den injiceras i andra komponenter i applikationen där den behövs.
@Configuration
public class AppConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}

