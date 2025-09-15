package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.data.model.MonthDTO;

import java.util.Date;

public class MonthControllerTestSupport {
    public static MonthDTO createMonthDTO(Long monthId){
        MonthDTO monthDTO = new MonthDTO();
        monthDTO.setId(monthId);
        monthDTO.setName("Oct");
        monthDTO.setValidTime(new Date());
        monthDTO.setCreatedBy("pooja");
        monthDTO.setUpdatedBy("pooja");
        monthDTO.setIsActive(true);
        monthDTO.setCreatedDate(new Date());
        monthDTO.setUpdatedDate(new Date());
        return monthDTO;
    }
}
