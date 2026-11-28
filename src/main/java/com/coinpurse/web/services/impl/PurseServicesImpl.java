package com.coinpurse.web.services.impl;

import com.coinpurse.web.domain.exceptions.ResourceNotFoundException;
import com.coinpurse.web.domain.exceptions.ValidationErrors;
import com.coinpurse.web.model.Currency;
import com.coinpurse.web.model.Purse;
import com.coinpurse.web.repository.CurrencyRepository;
import com.coinpurse.web.repository.PurseRepository;
import com.coinpurse.web.repository.UserRepository;
import com.coinpurse.web.services.PurseServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.coinpurse.web.constants.ErrorMessages.*;

@Service
public class PurseServicesImpl implements PurseServices {
    private final CurrencyRepository currencyRepository;
    private final PurseRepository purseRepository;

    @Autowired
    public PurseServicesImpl(PurseRepository purseRepository, CurrencyRepository currencyRepository) {
        this.purseRepository = purseRepository;
        this.currencyRepository = currencyRepository;
    }

    @Override
    public List<Purse> findAllPurses() {
        return purseRepository.findAll();
    }

    @Override
    public Purse findPurseById(long purseId){
        return purseRepository.findById(purseId)
                .orElseThrow(() -> new ResourceNotFoundException(PURSE_NOT_FOUND));
    }

    //Should this be a PurseDto?
    @Override
    public Purse savePurse(Purse purse) {
        return purseRepository.save(purse);
    }

    @Override
    public Purse updatePurse(Long purseId, String title, String description, Long currencyId) {
        Purse existingPurse = purseRepository.findById(purseId)
                .orElseThrow(() -> new ResourceNotFoundException(PURSE_NOT_FOUND));

        new ValidationErrors()
                .check(currencyId == null, CURRENCY_FIELD, CURRENCY_NULL)
                .throwIfAny();

        existingPurse.setTitle(title);
        existingPurse.setDescription(description);

        if(currencyId != null){ // Update currency only if currencyId is also specified
            Currency existingCurrency = currencyRepository.findById(currencyId)
                    .orElseThrow(() -> new ResourceNotFoundException(CURRENCY_NOT_FOUND));

            existingPurse.setCurrency(existingCurrency);
        }

        return existingPurse;
    }

    @Override
    public void delete(long purseId) {
        if(!purseRepository.existsById(purseId)) {
            throw new ResourceNotFoundException(PURSE_NOT_FOUND);
        }
        purseRepository.deleteById(purseId);
    }

    @Override
    public List<Purse> searchPurse(String query) {
        return purseRepository.searchPurse(query);
    }

}
