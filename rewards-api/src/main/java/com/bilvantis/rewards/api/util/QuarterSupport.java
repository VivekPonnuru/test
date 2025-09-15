package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Quarter;
import com.bilvantis.rewards.data.model.QuarterDTO;

public class QuarterSupport {

    public static void updateQuarterFromDto(Quarter quarter, QuarterDTO quarterDTO){
        quarter.setId(quarterDTO.getId());
        quarter.setName(quarterDTO.getName());
        quarter.setYear(quarterDTO.getYear());
        quarter.setValidTime(quarterDTO.getValidTime());
        quarter.setIsActive(quarterDTO.getIsActive());
        quarter.setCreatedBy(quarterDTO.getCreatedBy());
        quarter.setUpdatedBy(quarterDTO.getUpdatedBy());
        quarter.setUpdatedDate(quarterDTO.getUpdatedDate());
    }

    public static QuarterDTO convertQuarterEntityToQuarterDto(Quarter quarter){
        QuarterDTO quarterDTO = new QuarterDTO();
        quarterDTO.setId(quarter.getId());
        quarterDTO.setName(quarter.getName());
        quarterDTO.setYear(quarter.getYear());
        quarterDTO.setValidTime(quarter.getValidTime());
        quarterDTO.setIsActive(quarter.getIsActive());
        quarterDTO.setCreatedBy(quarter.getCreatedBy());
        quarterDTO.setCreatedDate(quarter.getCreatedDate());
        quarterDTO.setUpdatedBy(quarter.getUpdatedBy());
        quarterDTO.setUpdatedDate(quarter.getUpdatedDate());
        return quarterDTO;
    }

    public static Quarter convertQuarterDtoToQuarterEntity(QuarterDTO quarterDTO){
        Quarter quarter= new Quarter();
        quarter.setId(quarterDTO.getId());
        quarter.setName(quarterDTO.getName());
        quarter.setYear(quarterDTO.getYear());
        quarter.setValidTime(quarterDTO.getValidTime());
        quarter.setIsActive(quarterDTO.getIsActive());
        quarter.setCreatedBy(quarterDTO.getCreatedBy());
        quarter.setCreatedDate(quarterDTO.getCreatedDate());
        quarter.setUpdatedBy(quarterDTO.getUpdatedBy());
        quarter.setUpdatedDate(quarterDTO.getUpdatedDate());
        return quarter;
    }
}
