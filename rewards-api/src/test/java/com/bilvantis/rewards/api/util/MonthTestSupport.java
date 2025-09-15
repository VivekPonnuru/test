package com.bilvantis.rewards.api.util;


import com.bilvantis.rewards.dao.data.model.Month;
import com.bilvantis.rewards.data.model.MonthDTO;

import java.util.Date;

public class MonthTestSupport {
    public static Month createMonth(Long monthId){
        Month month = new Month();
        month.setId(monthId);
        month.setName("Jun");
        month.setValidTime(new Date());
        month.setCreatedBy("SYSTEM");
        month.setUpdatedBy("SYSTEM");
        month.setIsActive(true);
        month.setCreatedDate(new Date());
        month.setUpdatedDate(new Date());
        return month;
    }
    public static MonthDTO createMonthDTO(Long monthId){
        MonthDTO monthDTO = new MonthDTO();
        monthDTO.setId(monthId);
        monthDTO.setName("Oct");
        monthDTO.setValidTime(new Date());
        monthDTO.setCreatedBy("SYSTEM");
        monthDTO.setUpdatedBy("SYSTEM");
        monthDTO.setIsActive(true);
        monthDTO.setCreatedDate(new Date());
        monthDTO.setUpdatedDate(new Date());
        return monthDTO;
    }
    public static Month existingMonth(Long monthId){
        Month month = new Month();
        month.setId(monthId);
        month.setName("Jul");
        month.setValidTime(new Date());
        month.setCreatedBy("SYSTEM");
        month.setUpdatedBy("SYSTEM");
        month.setIsActive(true);
        month.setCreatedDate(new Date());
        month.setUpdatedDate(new Date());
        return month;
    }
}
