package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.LeadSurvey;
import com.bilvantis.rewards.data.model.LeadSurveyDTO;

import static com.bilvantis.rewards.api.util.EmployeeSupport.convertEmployeeDtoToEmployeeEntity;
import static com.bilvantis.rewards.api.util.EmployeeSupport.convertEmployeeEntityToEmployeeDto;
import static com.bilvantis.rewards.api.util.HalfYearlySupport.convertHAlfYearlyDTOToHalfYearly;
import static com.bilvantis.rewards.api.util.HalfYearlySupport.convertHAlfYearlyToHalfYearlyDTO;

public class LeadSurveySupport {

    public static LeadSurvey convertLeadSurveyDTOToLeadSurvey(LeadSurveyDTO leadSurveyDTO){

        LeadSurvey leadSurvey = new LeadSurvey();
        leadSurvey.setId(leadSurveyDTO.getId());
        leadSurvey.setMotivation(leadSurveyDTO.getMotivation());
        leadSurvey.setComments(leadSurveyDTO.getComments());
        leadSurvey.setAreasGood(leadSurveyDTO.getAreasGood());
        leadSurvey.setAreasEnhance(leadSurveyDTO.getAreasEnhance());
        leadSurvey.setDiscussIssues(leadSurveyDTO.getDiscussIssues());
        leadSurvey.setDiscussChallenges(leadSurveyDTO.getDiscussChallenges());
        leadSurvey.setMentoring(leadSurveyDTO.getMentoring());
        leadSurvey.setInputsFeedback(leadSurveyDTO.getInputsFeedback());
        leadSurvey.setEmployeeEngagementInitiatives(leadSurveyDTO.getEmployeeEngagementInitiatives());
        leadSurvey.setTransparency(leadSurveyDTO.getTransparency());
        leadSurvey.setManagerId(convertEmployeeDtoToEmployeeEntity(leadSurveyDTO.getManagerId()));
        leadSurvey.setEmployeeId(convertEmployeeDtoToEmployeeEntity(leadSurveyDTO.getEmployeeId()));
        leadSurvey.setHalfYearly(convertHAlfYearlyDTOToHalfYearly(leadSurveyDTO.getHalfYearly()));
        leadSurvey.setFlexibleWorkHours(leadSurveyDTO.getFlexibleWorkHours());
        leadSurvey.setFunctionalTechnicalAspects(leadSurveyDTO.getFunctionalTechnicalAspects());
        leadSurvey.setUpdateSkills(leadSurveyDTO.getUpdateSkills());
        leadSurvey.setCreatedBy(leadSurveyDTO.getCreatedBy());
        leadSurvey.setCreatedDate(leadSurveyDTO.getCreatedDate());
        leadSurvey.setUpdatedBy(leadSurveyDTO.getUpdatedBy());
        leadSurvey.setUpdatedDate(leadSurveyDTO.getUpdatedDate());
        leadSurvey.setIsActive(leadSurveyDTO.getIsActive());

        return leadSurvey;
    }
    public static  LeadSurveyDTO convertLeadSurveyToLeadSurveyDTO(LeadSurvey leadSurvey){

        LeadSurveyDTO leadSurveyDTO = new LeadSurveyDTO();

        leadSurveyDTO.setId(leadSurvey.getId());
        leadSurveyDTO.setComments(leadSurvey.getComments());
        leadSurveyDTO.setAreasGood(leadSurvey.getAreasGood());
        leadSurveyDTO.setAreasEnhance(leadSurvey.getAreasEnhance());
        leadSurveyDTO.setDiscussIssues(leadSurvey.getDiscussIssues());
        leadSurveyDTO.setDiscussChallenges(leadSurvey.getDiscussChallenges());
        leadSurveyDTO.setMentoring(leadSurvey.getMentoring());
        leadSurveyDTO.setInputsFeedback(leadSurvey.getInputsFeedback());
        leadSurveyDTO.setEmployeeEngagementInitiatives(leadSurvey.getEmployeeEngagementInitiatives());
        leadSurveyDTO.setTransparency(leadSurvey.getTransparency());
        leadSurveyDTO.setManagerId(convertEmployeeEntityToEmployeeDto(leadSurvey.getManagerId()));
        leadSurveyDTO.setEmployeeId(convertEmployeeEntityToEmployeeDto(leadSurvey.getEmployeeId()));
        leadSurveyDTO.setHalfYearly(convertHAlfYearlyToHalfYearlyDTO(leadSurvey.getHalfYearly()));
        leadSurveyDTO.setFlexibleWorkHours(leadSurvey.getFlexibleWorkHours());
        leadSurveyDTO.setFunctionalTechnicalAspects(leadSurvey.getFunctionalTechnicalAspects());
        leadSurveyDTO.setUpdateSkills(leadSurvey.getUpdateSkills());
        leadSurveyDTO.setMotivation(leadSurvey.getMotivation());
        leadSurveyDTO.setCreatedBy(leadSurvey.getCreatedBy());
        leadSurveyDTO.setUpdatedBy(leadSurvey.getUpdatedBy());
        leadSurveyDTO.setUpdatedDate(leadSurvey.getUpdatedDate());
        leadSurveyDTO.setCreatedDate(leadSurvey.getCreatedDate());
        leadSurveyDTO.setIsActive(leadSurvey.getIsActive());

        return leadSurveyDTO;
    }

}
