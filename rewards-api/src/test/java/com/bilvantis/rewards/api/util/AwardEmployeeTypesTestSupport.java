package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.bilvantis.rewards.api.util.AwardTestSupport.createAward;
import static com.bilvantis.rewards.api.util.AwardTestSupport.createAwardDTO;
import static com.bilvantis.rewards.api.util.EmployeeTypeTestSupport.createEmployeeType;
import static com.bilvantis.rewards.api.util.EmployeeTypeTestSupport.createEmployeeTypeDTO;

public class AwardEmployeeTypesTestSupport {
    public static AwardEmployeeTypes createAwardEmployeeTypes() {
        AwardEmployeeTypes awardEmployeeTypes = new AwardEmployeeTypes();
        awardEmployeeTypes.setId(1L);
        awardEmployeeTypes.setEligibleEmployeeType(createEmployeeType(1L));
        awardEmployeeTypes.setNomineeEmployeeType(createEmployeeType(2L));
        awardEmployeeTypes.setAward(createAward(1L));
        awardEmployeeTypes.setIsActive(true);
        awardEmployeeTypes.setCreatedBy("SYSTEM");
        awardEmployeeTypes.setUpdatedBy("SYSTEM");
        awardEmployeeTypes.setCreatedDate(new Date());
        awardEmployeeTypes.setUpdatedDate(new Date());
        return awardEmployeeTypes;
    }

    public static AwardEmployeeTypes createAwardEmployeeTypesById(Long id) {
        AwardEmployeeTypes awardEmployeeTypes = new AwardEmployeeTypes();
        awardEmployeeTypes.setId(id);
        awardEmployeeTypes.setEligibleEmployeeType(createEmployeeType(1L));
        awardEmployeeTypes.setNomineeEmployeeType(createEmployeeType(2L));
        awardEmployeeTypes.setAward(createAward(1L));
        awardEmployeeTypes.setIsActive(true);
        awardEmployeeTypes.setCreatedBy("SYSTEM");
        awardEmployeeTypes.setUpdatedBy("SYSTEM");
        awardEmployeeTypes.setCreatedDate(new Date());
        awardEmployeeTypes.setUpdatedDate(new Date());
        return awardEmployeeTypes;
    }

    public static AwardEmployeeTypesDTO createAwardEmployeeTypesDTO(Long id) {
        AwardEmployeeTypesDTO awardEmployeeTypes = new AwardEmployeeTypesDTO();
        awardEmployeeTypes.setId(id);
        awardEmployeeTypes.setEligibleEmployeeType(createEmployeeTypeDTO(1L));
        awardEmployeeTypes.setNomineeEmployeeType(createEmployeeTypeDTO(2L));
        awardEmployeeTypes.setAward(createAwardDTO(1L));
        awardEmployeeTypes.setIsActive(true);
        awardEmployeeTypes.setCreatedBy("SYSTEM");
        awardEmployeeTypes.setUpdatedBy("SYSTEM");
        awardEmployeeTypes.setCreatedDate(new Date());
        awardEmployeeTypes.setUpdatedDate(new Date());
        return awardEmployeeTypes;
    }

    public static AwardEmployeeTypesDTO updateAwardEmployeeTypesDTO(Long id) {
        AwardEmployeeTypesDTO awardEmployeeTypes = new AwardEmployeeTypesDTO();
        awardEmployeeTypes.setId(id);
        awardEmployeeTypes.setEligibleEmployeeType(createEmployeeTypeDTO(1L));
        awardEmployeeTypes.setNomineeEmployeeType(createEmployeeTypeDTO(2L));
        awardEmployeeTypes.setAward(createAwardDTO(1L));
        awardEmployeeTypes.setIsActive(true);
        awardEmployeeTypes.setCreatedBy("Jaya");
        awardEmployeeTypes.setUpdatedBy("Jaya");
        awardEmployeeTypes.setCreatedDate(new Date());
        awardEmployeeTypes.setUpdatedDate(new Date());
        return awardEmployeeTypes;
    }

    public static Page<AwardEmployeeTypes> createAwardEmployeeTypesPageData(List<Long> awardEmployeeTypesId) {
        List<AwardEmployeeTypes> awardEmployeeTypesList = new ArrayList<>();
        AwardEmployeeTypes awardEmployeeTypes = new AwardEmployeeTypes();
        awardEmployeeTypes.setId(1L);
        awardEmployeeTypes.setEligibleEmployeeType(createEmployeeType(1L));
        awardEmployeeTypes.setNomineeEmployeeType(createEmployeeType(1L));
        awardEmployeeTypes.setAward(createAward(1L));
        awardEmployeeTypes.setIsActive(true);
        awardEmployeeTypes.setCreatedBy("SYSTEM");
        awardEmployeeTypes.setUpdatedBy("SYSTEM");
        awardEmployeeTypes.setCreatedDate(new Date());
        awardEmployeeTypes.setUpdatedDate(new Date());
        awardEmployeeTypesList.add(awardEmployeeTypes);
        Page<AwardEmployeeTypes> awardEmployeeTypesPage = new PageImpl<>(awardEmployeeTypesList);
        return awardEmployeeTypesPage;
    }

    public static AwardEmployeeTypes createAwardEmployeeTypeISActiveFalse(Long id) {
        AwardEmployeeTypes awardEmployeeTypes = new AwardEmployeeTypes();
        awardEmployeeTypes.setId(id);
        awardEmployeeTypes.setEligibleEmployeeType(createEmployeeType(1L));
        awardEmployeeTypes.setNomineeEmployeeType(createEmployeeType(2L));
        awardEmployeeTypes.setAward(createAward(1L));
        awardEmployeeTypes.setIsActive(false);
        awardEmployeeTypes.setCreatedBy("SYSTEM");
        awardEmployeeTypes.setUpdatedBy("SYSTEM");
        awardEmployeeTypes.setCreatedDate(new Date());
        awardEmployeeTypes.setUpdatedDate(new Date());
        return awardEmployeeTypes;
    }


}
