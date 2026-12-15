package com.coinpurse.web.services;

import com.coinpurse.web.infrastructure.client.CurrencyApiClient;
import com.coinpurse.web.model.Currency;
import com.coinpurse.web.repository.CurrencyRepository;
import com.coinpurse.web.services.impl.CurrencyServicesImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.assertj.core.api.Assertions;

@ExtendWith(MockitoExtension.class)
public class CurrencyServicesImplTest {

    private static final ObjectMapper mapper = new ObjectMapper();

    @Mock
    CurrencyRepository currencyRepository;

    @Mock
    CurrencyApiClient currencyApiClient;

    @InjectMocks
    CurrencyServicesImpl currencyServicesImpl;

    private static Map<String, String> loadCurrencies() throws IOException {
        try(InputStream json = CurrencyServicesImplTest.class.getResourceAsStream("/currencies.json")){
            assertNotNull(json);
            Map<String, String> currencies = mapper.readValue(json, new TypeReference<Map<String, String>>() {
            });
            return currencies;
        }
    }

    @Test
    void refreshCurrencies_FetchesCurrencies_SavesCurrency() throws IOException {
        Map<String, String> currencies = loadCurrencies();
        when(currencyApiClient.fetchCurrenciesByDate(any())).thenReturn(Mono.just(currencies));
        when(currencyRepository.findAll()).thenReturn(new ArrayList<Currency>());
        LocalDate localDate = LocalDate.now();

        Map<String, String> fetchedCurrencies = currencyServicesImpl.refreshCurrencies(localDate).block();

        assertNotNull(fetchedCurrencies);
        assertNotNull(fetchedCurrencies.get("eur"));
        verify(currencyRepository, atLeastOnce()).saveAll(notNull());
    }

    @Test
    void refreshCurrencies_DoesNotFetchCurrencies_DoesNotSaveCurrency() throws IOException {
        Map<String, String> currencies = loadCurrencies();
        List<Currency> currencyList = new ArrayList<>();
        currencies.forEach((key, value) -> {
            Currency currencyEntity = new Currency();
            currencyEntity.setCurrency(key);
            currencyList.add(currencyEntity);
        });
        when(currencyApiClient.fetchCurrenciesByDate(any())).thenReturn(Mono.just(currencies));
        when(currencyRepository.findAll()).thenReturn(currencyList);
        LocalDate localDate = LocalDate.now();

        Map<String, String> fetchedCurrencies = currencyServicesImpl.refreshCurrencies(localDate).block();

        assertNotNull(fetchedCurrencies);
        verify(currencyRepository, never()).saveAll(any());
    }

    @Test
    void refreshCurrencies_MethodThrowsException_ExceptionIsThrown(){
        when(currencyApiClient.fetchCurrenciesByDate(any())).thenThrow(WebClientResponseException.class);

        assertThatThrownBy(() -> currencyServicesImpl.refreshCurrencies(LocalDate.now()).block())
                .isInstanceOf(WebClientResponseException.class);
    }

    @Test
    void refreshExchangeRates_MethodThrowsException_ExceptionIsThrown(){
        when(currencyApiClient.refreshCurrencyExchangeRates()).thenThrow(WebClientResponseException.class);

        assertThatThrownBy(() -> currencyServicesImpl.refreshExchangeRates().block())
                .isInstanceOf(WebClientResponseException.class);
    }


}
