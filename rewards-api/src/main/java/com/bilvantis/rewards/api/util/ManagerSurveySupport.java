package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.ManagerSurvey;
import com.bilvantis.rewards.data.model.ManagerSurveyDTO;

import static com.bilvantis.rewards.api.util.EmployeeSupport.convertEmployeeDtoToEmployeeEntity;
import static com.bilvantis.rewards.api.util.EmployeeSupport.convertEmployeeEntityToEmployeeDto;
import static com.bilvantis.rewards.api.util.HalfYearlySupport.convertHAlfYearlyDTOToHalfYearly;
import static com.bilvantis.rewards.api.util.HalfYearlySupport.convertHAlfYearlyToHalfYearlyDTO;

public class ManagerSurveySupport {

    public static ManagerSurvey convertManagerSurveyDTOToManagerSurvey(ManagerSurveyDTO managerSurveyDTO){

        ManagerSurvey managerSurvey = new ManagerSurvey();
        managerSurvey.setId(managerSurveyDTO.getId());
        managerSurvey.setMotivation(managerSurveyDTO.getMotivation());
        managerSurvey.setComments(managerSurveyDTO.getComments());
        managerSurvey.setAreasGood(managerSurveyDTO.getAreasGood());
        managerSurvey.setAreasEnhance(managerSurveyDTO.getAreasEnhance());
        managerSurvey.setDiscussChallenges(managerSurveyDTO.getDiscussChallenges());
        managerSurvey.setEmployeeEngagementInitiatives(managerSurveyDTO.getEmployeeEngagementInitiatives());
        managerSurvey.setTransparency(managerSurveyDTO.getTransparency());
        managerSurvey.setManagerId(convertEmployeeDtoToEmployeeEntity(managerSurveyDTO.getManagerId()));
        managerSurvey.setEmployeeId(convertEmployeeDtoToEmployeeEntity(managerSurveyDTO.getEmployeeId()));
        managerSurvey.setHalfYearly(convertHAlfYearlyDTOToHalfYearly(managerSurveyDTO.getHalfYearly()));
        managerSurvey.setFlexibleWorkHours(managerSurveyDTO.getFlexibleWorkHours());
        managerSurvey.setFunctionalTechnicalAspects(managerSurveyDTO.getFunctionalTechnicalAspects());
        managerSurvey.setUpdateSkills(managerSurveyDTO.getUpdateSkills());
        managerSurvey.setCreatedBy(managerSurveyDTO.getCreatedBy());
        managerSurvey.setCreatedDate(managerSurveyDTO.getCreatedDate());
        managerSurvey.setUpdatedBy(managerSurveyDTO.getUpdatedBy());
        managerSurvey.setUpdatedDate(managerSurveyDTO.getUpdatedDate());
        managerSurvey.setIsActive(managerSurveyDTO.getIsActive());

        return managerSurvey;
    }

    public static ManagerSurveyDTO convertManagerSurveyToManagerSurveyDTO(ManagerSurvey managerSurvey){

        ManagerSurveyDTO managerSurveyDTO = new ManagerSurveyDTO();
        managerSurveyDTO.setId(managerSurvey.getId());
        managerSurveyDTO.setComments(managerSurvey.getComments());
        managerSurveyDTO.setAreasGood(managerSurvey.getAreasGood());
        managerSurveyDTO.setAreasEnhance(managerSurvey.getAreasEnhance());
        managerSurveyDTO.setDiscussChallenges(managerSurvey.getDiscussChallenges());
        managerSurveyDTO.setEmployeeEngagementInitiatives(managerSurvey.getEmployeeEngagementInitiatives());
        managerSurveyDTO.setTransparency(managerSurvey.getTransparency());
        managerSurveyDTO.setManagerId(convertEmployeeEntityToEmployeeDto(managerSurvey.getManagerId()));
        managerSurveyDTO.setEmployeeId(convertEmployeeEntityToEmployeeDto(managerSurvey.getEmployeeId()));
        managerSurveyDTO.setHalfYearly(convertHAlfYearlyToHalfYearlyDTO(managerSurvey.getHalfYearly()));
        managerSurveyDTO.setFlexibleWorkHours(managerSurvey.getFlexibleWorkHours());
        managerSurveyDTO.setFunctionalTechnicalAspects(managerSurvey.getFunctionalTechnicalAspects());
        managerSurveyDTO.setUpdateSkills(managerSurvey.getUpdateSkills());
        managerSurveyDTO.setMotivation(managerSurvey.getMotivation());
        managerSurveyDTO.setCreatedBy(managerSurvey.getCreatedBy());
        managerSurveyDTO.setUpdatedBy(managerSurvey.getUpdatedBy());
        managerSurveyDTO.setUpdatedDate(managerSurvey.getUpdatedDate());
        managerSurveyDTO.setCreatedDate(managerSurvey.getCreatedDate());
        managerSurveyDTO.setIsActive(managerSurvey.getIsActive());
        return managerSurveyDTO;
    }

}
