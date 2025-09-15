package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;
import org.springframework.data.domain.Page;

import java.io.Serializable;

public interface AwardEmployeeTypesService<I extends AwardEmployeeTypesDTO,ID extends Serializable>{
    I createAwardEmployeeTypes(I awardEmployeeTypesDTO);

    Page<I> getAllAwardEmployeeTypes(Integer pageNumber, Integer size, ID eligibleEmployeeType, ID nomineeEmployeeType, ID awardId);

    I getAwardEmployeeTypesById(ID id);

    I updateAwardEmployeeTypesById(ID id, I awardEmployeeTypesDTO);

    void deleteAwardEmployeeTypesById(ID id);

}
