package com.bilvantis.rewards.api.validation;

import com.bilvantis.rewards.data.model.AwardDTO;

import java.io.Serializable;

public interface AwardValidation<I extends AwardDTO,ID extends Serializable> {
    void validateAwardByNameAndFrequencyId(I awardDTO);

}
