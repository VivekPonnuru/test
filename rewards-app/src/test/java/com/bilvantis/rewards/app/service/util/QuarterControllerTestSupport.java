package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.data.model.QuarterDTO;

import java.util.Date;

public class QuarterControllerTestSupport {

    public static QuarterDTO createQuarterDTO(Long quarterId) {
        QuarterDTO quarterDTO = new QuarterDTO();
        quarterDTO.setId(quarterId);
        quarterDTO.setName("Q2");
        quarterDTO.setYear("2023");
        quarterDTO.setValidTime(new Date());
        quarterDTO.setIsActive(true);
        quarterDTO.setCreatedBy("arjun");
        quarterDTO.setCreatedDate(new Date());
        quarterDTO.setUpdatedBy("arjun");
        quarterDTO.setUpdatedDate(new Date());
        return quarterDTO;
    }

}
