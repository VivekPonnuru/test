package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.HalfYearly;
import com.bilvantis.rewards.data.model.HalfYearlyDTO;

public class HalfYearlySupport {

    public static HalfYearly convertHAlfYearlyDTOToHalfYearly(HalfYearlyDTO halfYearlyDTO){

        HalfYearly halfYearly = new HalfYearly();
        halfYearly.setId(halfYearlyDTO.getId());
        halfYearly.setName(halfYearlyDTO.getName());
        halfYearly.setValidTime(halfYearlyDTO.getValidTime());
        halfYearly.setIsActive(halfYearlyDTO.getIsActive());
        halfYearly.setUpdatedDate(halfYearlyDTO.getUpdatedDate());
        halfYearly.setUpdatedBy(halfYearlyDTO.getUpdatedBy());
        halfYearly.setCreatedBy(halfYearlyDTO.getCreatedBy());
        halfYearly.setCreatedDate(halfYearlyDTO.getCreatedDate());

        return halfYearly;
    }

    public static HalfYearlyDTO convertHAlfYearlyToHalfYearlyDTO(HalfYearly halfYearly){

      HalfYearlyDTO halfYearlyDTO = new HalfYearlyDTO();
        halfYearlyDTO.setId(halfYearly.getId());
        halfYearlyDTO.setName(halfYearly.getName());
        halfYearlyDTO.setValidTime(halfYearly.getValidTime());
        halfYearlyDTO.setIsActive(halfYearly.getIsActive());
        halfYearlyDTO.setUpdatedDate(halfYearly.getUpdatedDate());
        halfYearlyDTO.setUpdatedBy(halfYearly.getUpdatedBy());
        halfYearlyDTO.setCreatedBy(halfYearly.getCreatedBy());
        halfYearlyDTO.setCreatedDate(halfYearly.getCreatedDate());

        return halfYearlyDTO;
    }
}
