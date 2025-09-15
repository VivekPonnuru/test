package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;

import java.util.Date;

import static com.bilvantis.rewards.app.service.util.AwardControllerTestSupport.createAwardDTO;
import static com.bilvantis.rewards.app.service.util.EmployeeTypeControllerTestSupport.*;

public class AwardEmployeeTypeControllerTestSupport {
    public static AwardEmployeeTypesDTO createAwardEmployeeTypeDTOForControllerTest(Long id) {
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = new AwardEmployeeTypesDTO();
        awardEmployeeTypesDTO.setId(id);
        awardEmployeeTypesDTO.setEligibleEmployeeType(createEmployeeTypeDTO(id));
        awardEmployeeTypesDTO.setNomineeEmployeeType(createEmployeeTypeForNomineeEmployeeDTO());
        awardEmployeeTypesDTO.setAward(createAwardDTO(id));
        awardEmployeeTypesDTO.setCreatedBy("admin");
        awardEmployeeTypesDTO.setCreatedDate(new Date());
        awardEmployeeTypesDTO.setUpdatedBy("admin");
        awardEmployeeTypesDTO.setUpdatedDate(new Date());
        return awardEmployeeTypesDTO;
    }

    public static AwardEmployeeTypesDTO updateAwardEmployeeTypeDTOForControllerTest(Long id) {
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = new AwardEmployeeTypesDTO();
        awardEmployeeTypesDTO.setId(id);
        awardEmployeeTypesDTO.setEligibleEmployeeType(updateEmployeeTypeDTO(id));
        awardEmployeeTypesDTO.setNomineeEmployeeType(createEmployeeTypeForNomineeEmployeeDTO());
        awardEmployeeTypesDTO.setAward(createAwardDTO(id));
        awardEmployeeTypesDTO.setCreatedBy("admin");
        awardEmployeeTypesDTO.setCreatedDate(new Date());
        awardEmployeeTypesDTO.setUpdatedBy("admin");
        awardEmployeeTypesDTO.setUpdatedDate(new Date());
        return awardEmployeeTypesDTO;
    }
}
