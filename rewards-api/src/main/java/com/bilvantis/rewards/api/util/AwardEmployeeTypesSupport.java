package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;

import java.util.List;

import static com.bilvantis.rewards.api.util.EmployeeTypeSupport.*;
import static com.bilvantis.rewards.api.util.EmployeeTypeSupport.convertEmployeeTypeEntityToEmployeeTypeDto;
import static com.bilvantis.rewards.api.util.AwardSupport.*;

public class AwardEmployeeTypesSupport {

    public static AwardEmployeeTypesDTO convertAwardEmployeeTypesEntitytoAwardEmployeeTypesDTO(AwardEmployeeTypes awardEmployeeTypes) {
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = new AwardEmployeeTypesDTO();
        awardEmployeeTypesDTO.setId(awardEmployeeTypes.getId());
        awardEmployeeTypesDTO.setAward(convertAwardEntityToAwardDTO(awardEmployeeTypes.getAward()));
        awardEmployeeTypesDTO.setEligibleEmployeeType(convertEmployeeTypeEntityToEmployeeTypeDto(awardEmployeeTypes.getEligibleEmployeeType()));
        awardEmployeeTypesDTO.setNomineeEmployeeType(convertEmployeeTypeEntityToEmployeeTypeDto(awardEmployeeTypes.getNomineeEmployeeType()));
        awardEmployeeTypesDTO.setIsActive(awardEmployeeTypes.getIsActive());
        awardEmployeeTypesDTO.setCreatedDate(awardEmployeeTypes.getCreatedDate());
        awardEmployeeTypesDTO.setCreatedBy(awardEmployeeTypes.getCreatedBy());
        awardEmployeeTypesDTO.setUpdatedDate(awardEmployeeTypes.getUpdatedDate());
        awardEmployeeTypesDTO.setUpdatedBy(awardEmployeeTypes.getUpdatedBy());
        return awardEmployeeTypesDTO;

    }

    public static AwardEmployeeTypes convertAwardEmployeeTypesDTOToAwardEmployeeTypesEntity(AwardEmployeeTypesDTO awardEmployeeTypesDTO) {
        AwardEmployeeTypes awardEmployeeTypes = new AwardEmployeeTypes();
        awardEmployeeTypes.setId(awardEmployeeTypesDTO.getId());
        awardEmployeeTypes.setAward(convertAwardDTOToAwardEntity(awardEmployeeTypesDTO.getAward()));
        awardEmployeeTypes.setEligibleEmployeeType(convertEmployeeTypeDtoToEmployeeTypeEntity(awardEmployeeTypesDTO.getEligibleEmployeeType()));
        awardEmployeeTypes.setNomineeEmployeeType(convertEmployeeTypeDtoToEmployeeTypeEntity(awardEmployeeTypesDTO.getNomineeEmployeeType()));
        awardEmployeeTypes.setIsActive(awardEmployeeTypesDTO.getIsActive());
        awardEmployeeTypes.setCreatedDate(awardEmployeeTypesDTO.getCreatedDate());
        awardEmployeeTypes.setCreatedBy(awardEmployeeTypesDTO.getCreatedBy());
        awardEmployeeTypes.setUpdatedDate(awardEmployeeTypesDTO.getUpdatedDate());
        awardEmployeeTypes.setUpdatedBy(awardEmployeeTypesDTO.getUpdatedBy());
        return awardEmployeeTypes;
    }

    public static void updateAwardEmployeeTypesFromDto(AwardEmployeeTypes awardEmployeeTypes, AwardEmployeeTypesDTO awardEmployeeTypesDTO) {
        awardEmployeeTypes.setId(awardEmployeeTypesDTO.getId());
        awardEmployeeTypes.setAward(convertAwardDTOToAwardEntity(awardEmployeeTypesDTO.getAward()));
        awardEmployeeTypes.setNomineeEmployeeType(convertEmployeeTypeDtoToEmployeeTypeEntity(awardEmployeeTypesDTO.getNomineeEmployeeType()));
        awardEmployeeTypes.setEligibleEmployeeType(convertEmployeeTypeDtoToEmployeeTypeEntity(awardEmployeeTypesDTO.getEligibleEmployeeType()));
        awardEmployeeTypes.setIsActive(awardEmployeeTypesDTO.getIsActive());
        awardEmployeeTypes.setCreatedBy(awardEmployeeTypesDTO.getCreatedBy());
        awardEmployeeTypes.setUpdatedBy(awardEmployeeTypesDTO.getUpdatedBy());
        awardEmployeeTypes.setUpdatedDate(awardEmployeeTypesDTO.getUpdatedDate());

    }

    public static List<Long> fetchNomineeEmployeeTypeIds(List<AwardEmployeeTypes> awardEmployeeTypes) {
        return awardEmployeeTypes.stream().map(
                awardEmployeeType -> awardEmployeeType.getNomineeEmployeeType().getId()).toList();
    }

    public static List<Long> fetchNominatedByEmployeeTypeIds(List<AwardEmployeeTypes> awardEmployeeTypes) {
        return awardEmployeeTypes.stream().map(
                awardEmployeeType -> awardEmployeeType.getEligibleEmployeeType().getId()).toList();
    }
}
