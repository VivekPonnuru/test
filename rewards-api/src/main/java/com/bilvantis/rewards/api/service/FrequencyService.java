package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.FrequencyDTO;
import jakarta.validation.Valid;

import java.io.Serializable;
import java.util.List;


public interface FrequencyService<I extends FrequencyDTO, ID extends Serializable> {

    I createFrequency(I frequencyDTO);

    List<I> getAllFrequencies();

    I getFrequencyById(ID id);

    I updateFrequency(ID id, I frequencyDTO);

    void deleteFrequency(ID id);

}
