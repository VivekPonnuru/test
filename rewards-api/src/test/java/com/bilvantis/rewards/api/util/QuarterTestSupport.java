package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Quarter;
import com.bilvantis.rewards.data.model.QuarterDTO;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

public class QuarterTestSupport {

    public static Quarter createQuarter(Long quarterId) {
        Quarter quarter = new Quarter();
        quarter.setId(quarterId);
        quarter.setName("Q2");
        quarter.setYear("2023");
        quarter.setValidTime(new Date());
        quarter.setIsActive(true);
        quarter.setCreatedBy("arjun");
        quarter.setCreatedDate(new Date());
        quarter.setUpdatedBy("arjun");
        quarter.setUpdatedDate(new Date());
        return quarter;
    }

    public static Quarter existingQuarter(Long quarterId) {
        Quarter quarter = new Quarter();
        quarter.setId(quarterId);
        quarter.setName("Q3");
        quarter.setYear("2023");
        quarter.setValidTime(new Date());
        quarter.setIsActive(true);
        quarter.setCreatedBy("arjun");
        quarter.setCreatedDate(new Date());
        quarter.setUpdatedBy("arjun");
        quarter.setUpdatedDate(new Date());
        return quarter;
    }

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

    public static QuarterDTO createQuarterMismatchDTO(Long quarterId) {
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

    public static QuarterDTO createExpiredQuarterDTO() {
        QuarterDTO quarterDTO = new QuarterDTO();
        quarterDTO.setId(2L);
        quarterDTO.setName("Q2");
        quarterDTO.setYear("2023");
        LocalDateTime validTime = LocalDateTime.now().minusMinutes(31); // 31 minutes ago
        quarterDTO.setValidTime(Date.from(validTime.atZone(ZoneId.systemDefault()).toInstant()));
        quarterDTO.setIsActive(true);
        quarterDTO.setCreatedBy("arjun");
        quarterDTO.setCreatedDate(new Date());
        quarterDTO.setUpdatedBy("arjun");
        quarterDTO.setUpdatedDate(new Date());
        return quarterDTO;
    }

    public static QuarterDTO createQuarterDTO() {
        QuarterDTO quarterDTO = new QuarterDTO();
        quarterDTO.setId(2L);
        quarterDTO.setName("Q2");
        quarterDTO.setYear("2023");
        Calendar futureDate = Calendar.getInstance();
        futureDate.add(Calendar.DAY_OF_MONTH, 1);
        quarterDTO.setValidTime(futureDate.getTime());
        quarterDTO.setIsActive(true);
        quarterDTO.setCreatedBy("arjun");
        quarterDTO.setCreatedDate(new Date());
        quarterDTO.setUpdatedBy("arjun");
        quarterDTO.setUpdatedDate(new Date());
        return quarterDTO;
    }

}
