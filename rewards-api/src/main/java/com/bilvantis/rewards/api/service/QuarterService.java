package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.QuarterDTO;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

public interface QuarterService<I extends QuarterDTO, ID extends Serializable> {

    I createQuarter(I quarterDTO);

    List<I> getAllQuarters();

    I getQuarterById(ID id);

    I updateQuarter(ID id, I quarterDTO);

    void deleteQuarterById(ID id);

    I fetchActiveQuarter();

    Set<String> getAllYears();

    List<I> getAllQuartersInThatYear(String year);
}
