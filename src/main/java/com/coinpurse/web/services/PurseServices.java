package com.coinpurse.web.services;

import com.coinpurse.web.model.Purse;

import java.util.List;

public interface PurseServices {
    List<Purse> findAllPurses();
    Purse savePurse(Purse purse);

    Purse findPurseById(long purseId);

    Purse updatePurse(Long purseId, String title, String description, Long currencyId);

    void delete(long purseId);
    List<Purse> searchPurse(String query);
}
