package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.HalfYearlyDTO;

import java.util.List;

public interface HalfYearlyService<I extends HalfYearlyDTO> {

    I createHalfYearly(I halfYearlyDTO);

    List<I> getAllHalfYears();

    I fetchActiveHalfYear();

    I updateHalfYear(I halfYearlyDTO);
}
