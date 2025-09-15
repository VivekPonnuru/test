package com.bilvantis.rewards.api.validation;

import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;

import java.io.Serializable;

public interface AwardEmployeeTypesValidation<I extends AwardEmployeeTypesDTO,ID extends Serializable>  {
    void validatingAwardEmployeeTypeByAwardAndEligibleEmployeeTypeAndNomineeEmployeeType(I awardEmployeeTypesDTO);

}
