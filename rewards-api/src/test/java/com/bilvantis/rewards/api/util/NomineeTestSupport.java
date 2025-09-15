package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Nominee;
import com.bilvantis.rewards.data.model.NomineeDTO;

import java.util.Date;

import static com.bilvantis.rewards.api.util.AwardTestSupport.createAward;
import static com.bilvantis.rewards.api.util.AwardTestSupport.createAwardDTO;
import static com.bilvantis.rewards.api.util.EmployeeTestSupport.*;
import static com.bilvantis.rewards.api.util.QuarterTestSupport.createQuarter;
import static com.bilvantis.rewards.api.util.QuarterTestSupport.createQuarterDTO;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.QUARTER_ID_1;


public class NomineeTestSupport {
    public static Nominee createNominee(Long nomineeId) {
        Nominee nominee = new Nominee();
        nominee.setId(nomineeId);
        nominee.setNomineeEmployee(createNomineeEmployee());
        nominee.setNominatedByEmployee(createNominatedByEmployee(nomineeId));
        nominee.setAward(createAward(1L));
        nominee.setQuarter(createQuarter(QUARTER_ID_1));
        nominee.setAverageRating(2f);
        nominee.setComments("test");
        nominee.setIsActive(true);
        nominee.setCreatedBy("Pooja");
        nominee.setUpdatedBy("Pooja");
        nominee.setCreatedDate(new Date());
        nominee.setUpdatedDate(new Date());
        return nominee;
    }

    public static NomineeDTO createNomineeDTO(Long nomineeId) {
        NomineeDTO nomineeDTO = new NomineeDTO();
        nomineeDTO.setId(nomineeId);
        nomineeDTO.setNomineeEmployee(createNomineeEmployeeDTO());
        nomineeDTO.setNominatedByEmployee(createNominatedByEmployeeDTO());
        nomineeDTO.setAward(createAwardDTO(1L));
        nomineeDTO.setQuarter(createQuarterDTO(QUARTER_ID_1));
        nomineeDTO.setAverageRating(2f);
        nomineeDTO.setComments("test");
        nomineeDTO.setIsActive(true);
        nomineeDTO.setCreatedBy("Pooja");
        nomineeDTO.setUpdatedBy("Pooja");
        nomineeDTO.setCreatedDate(new Date());
        nomineeDTO.setUpdatedDate(new Date());
        return nomineeDTO;
    }
}
