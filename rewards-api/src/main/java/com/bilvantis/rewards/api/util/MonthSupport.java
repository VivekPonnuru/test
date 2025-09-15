package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Month;
import com.bilvantis.rewards.data.model.MonthDTO;

public class MonthSupport {

    public static Month convertMonthDtoToMonthEntity(MonthDTO monthDTO){
        Month month = new Month();
        month.setId(monthDTO.getId());
        month.setName(monthDTO.getName());
        month.setValidTime(monthDTO.getValidTime());
        month.setIsActive(monthDTO.getIsActive());
        month.setCreatedBy(monthDTO.getCreatedBy());
        month.setCreatedDate(monthDTO.getCreatedDate());
        month.setUpdatedBy(monthDTO.getUpdatedBy());
        month.setUpdatedDate(monthDTO.getUpdatedDate());
        return month;
    }
    public static MonthDTO convertMonthEntityToMonthDto(Month month){
        MonthDTO monthDTO = new MonthDTO();
        monthDTO.setId(month.getId());
        monthDTO.setName(month.getName());
        monthDTO.setValidTime(month.getValidTime());
        monthDTO.setIsActive(month.getIsActive());
        monthDTO.setCreatedBy(month.getCreatedBy());
        monthDTO.setCreatedDate(month.getCreatedDate());
        monthDTO.setUpdatedBy(month.getUpdatedBy());
        monthDTO.setUpdatedDate(month.getUpdatedDate());
        return monthDTO;
    }
    public static void updateMonthFromDto(Month month, MonthDTO monthDTO){
        month.setId(monthDTO.getId());
        month.setName(monthDTO.getName());
        month.setValidTime(monthDTO.getValidTime());
        month.setIsActive(monthDTO.getIsActive());
        month.setCreatedBy(monthDTO.getCreatedBy());
        month.setUpdatedBy(monthDTO.getUpdatedBy());
        month.setUpdatedDate(monthDTO.getUpdatedDate());
    }
}
