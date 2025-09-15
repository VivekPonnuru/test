package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.data.model.NomineeDTO;

import java.util.Date;

import static com.bilvantis.rewards.app.service.util.AwardControllerTestSupport.createAwardDTO;
import static com.bilvantis.rewards.app.service.util.EmployeeControllerTestSupport.createNominatedByEmployeeDTO;
import static com.bilvantis.rewards.app.service.util.EmployeeControllerTestSupport.createNomineeEmployeeDTO;
import static com.bilvantis.rewards.app.service.util.QuarterControllerTestSupport.createQuarterDTO;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.QUARTER_ID_1;

public class NomineeControllerTestSupport {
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

