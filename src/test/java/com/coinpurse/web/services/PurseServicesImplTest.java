package com.coinpurse.web.services;

import com.coinpurse.web.domain.exceptions.ResourceNotFoundException;
import com.coinpurse.web.model.Currency;
import com.coinpurse.web.model.Purse;
import com.coinpurse.web.repository.CurrencyRepository;
import com.coinpurse.web.repository.PurseRepository;
import com.coinpurse.web.repository.UserRepository;
import com.coinpurse.web.services.impl.PurseServicesImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PurseServicesImplTest {
    @Mock
    private PurseRepository purseRepository;

    @Mock
    private CurrencyRepository currencyRepository;

    @InjectMocks
    private PurseServicesImpl purseServices;


    @Test
    void savePurse_savesAndReturnsPurse() {
        // Set up default object to return on save
        Purse purse = new Purse();
        purse.setId(1L);
        when(purseRepository.save(any(Purse.class))).thenReturn(purse);

        // Try to save result
        Purse result = purseServices.savePurse(purse);
        assertNotNull(result); // Saved result must not be null
        assertEquals(purse.getId(), result.getId()); // The id must match the stubbed obj
        verify(purseRepository).save(purse); // Make sure save was actually called at least once
    }

    @Test
    void findPurseById_findsAPurse() {
        // Set up default object to return on findById
        Purse purse = new Purse();
        purse.setId(1L);
        when(purseRepository.findById(any(Long.class))).thenReturn(Optional.of(purse));

        // Try to find purse
        Purse result = purseServices.findPurseById(1L);
        assertNotNull(result);
        assertEquals(purse, result);
    }

    @Test
    void findPurse_PurseNotFound_ExceptionThrown(){
        when(purseRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purseServices.findPurseById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deletePurse_WhenPursePresent_IsDeleted(){
        when(purseRepository.existsById(1L)).thenReturn(true);
        purseServices.delete(1L);
        verify(purseRepository).deleteById(1L);
    }

    @Test
    void deletePurse_WhenPurseNotPresent_ExceptionThrown(){
        when(purseRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> purseServices.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findAllPurses_FindsPurses(){
        when(purseRepository.findAll()).thenReturn(new ArrayList<Purse>());

        assertThat(purseServices.findAllPurses()).isInstanceOf(List.class);
        assertNotNull(purseServices.findAllPurses());
    }

    @Test
    void searchPurse_WhenPursePresent_FindsPurse(){
        List<Purse> purseList = new ArrayList<>();
        Purse purseToFind = new Purse();
        purseToFind.setId(1L);
        purseToFind.setTitle("title_toFind");
        purseList.add(purseToFind);

        when(purseRepository.searchPurse("title")).thenReturn(purseList);

        assertThat(purseServices.searchPurse("title"))
                .hasSize(1)
                .containsExactly(purseToFind);

        verify(purseRepository, atLeastOnce()).searchPurse("title");
    }

    @Test
    void updatePurse_WhenPurseNotPresent_ThrowsException(){
        when(purseRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> purseServices.updatePurse(1L, "", "", 1L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(purseRepository, atLeastOnce()).findById(any());
    }

    @Test
    void updatePurse_WhenPursePresent_UpdatesPurse(){
        Currency currencyToReturn = new Currency();
        currencyToReturn.setId(1L);
        // Expected currency
        Currency expectedCurrency = new Currency();
        expectedCurrency.setId(2L);

        Purse purseToReturn = new Purse();
        purseToReturn.setId(1L);
        purseToReturn.setTitle("Old_Title");
        purseToReturn.setDescription("Old_Description");
        purseToReturn.setCurrency(currencyToReturn);

        when(currencyRepository.findById(2L)).thenReturn(Optional.of(expectedCurrency));
        when(purseRepository.findById(1L)).thenReturn(Optional.of(purseToReturn));

        Purse updatedPurse = purseServices.updatePurse(1L, "New_Title", "New_Description", 2L);

        // Expected purse
        assertThat(updatedPurse.getId()).isEqualTo(1L);
        assertThat(updatedPurse.getTitle()).isEqualTo("New_Title");
        assertThat(updatedPurse.getDescription()).isEqualTo("New_Description");
        assertThat(updatedPurse.getCurrency()).isSameAs(expectedCurrency);
    }

    @Test
    void updatePurse_WhenPursePresentButCurrencyDoesNotExists_ThrowException(){
        Currency currencyToReturn = new Currency();
        currencyToReturn.setId(1L);

        Purse purseToReturn = new Purse();
        purseToReturn.setId(1L);
        purseToReturn.setTitle("Old_Title");
        purseToReturn.setDescription("Old_Description");
        purseToReturn.setCurrency(currencyToReturn);

        // Expected currency
        Currency expectedCurrency = new Currency();
        expectedCurrency.setId(2L);
        when(currencyRepository.findById(2L)).thenReturn(Optional.empty());
        when(purseRepository.findById(1L)).thenReturn(Optional.of(purseToReturn));

        assertThatThrownBy(() -> purseServices.updatePurse(1L, "New_Title", "New_Description", 2L))
                .isInstanceOf(ResourceNotFoundException.class);

    }

}
