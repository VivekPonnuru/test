package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Awardees;
import com.bilvantis.rewards.data.model.AwardeesDTO;

import java.util.Objects;

public class AwardeesSupport {

    public static void updateAwardeeFromDto(Awardees awardees, AwardeesDTO awardeesDTO) {
        awardees.setId(awardeesDTO.getId());
        awardees.setEmployee(EmployeeSupport.convertEmployeeDtoToEmployeeEntity(awardeesDTO.getEmployee()));
        awardees.setAward(AwardSupport.convertAwardDTOToAwardEntity(awardeesDTO.getAward()));
        awardees.setQuarter(QuarterSupport.convertQuarterDtoToQuarterEntity(awardeesDTO.getQuarter()));
        awardees.setIsActive(awardeesDTO.getIsActive());
        awardees.setCreatedBy(awardeesDTO.getCreatedBy());
        awardees.setUpdatedBy(awardeesDTO.getUpdatedBy());
        awardees.setUpdatedDate(awardeesDTO.getUpdatedDate());
    }

    public static AwardeesDTO convertAwardeeEntityToAwardeeDto(Awardees awardees) {
        AwardeesDTO awardeesDTO = new AwardeesDTO();
        awardeesDTO.setId(awardees.getId());
        if(Objects.nonNull(awardees.getEmployee())) {
            awardeesDTO.setEmployee(EmployeeSupport.convertEmployeeEntityToEmployeeDto(awardees.getEmployee()));
        }
        awardeesDTO.setAward(AwardSupport.convertAwardEntityToAwardDTO(awardees.getAward()));
        awardeesDTO.setQuarter(QuarterSupport.convertQuarterEntityToQuarterDto(awardees.getQuarter()));
        if(Objects.nonNull(awardees.getMonth())) {
            awardeesDTO.setMonth(MonthSupport.convertMonthEntityToMonthDto(awardees.getMonth()));
        }
        awardeesDTO.setTeamName(awardees.getTeamName());
        awardeesDTO.setIsActive(awardees.getIsActive());
        awardeesDTO.setCreatedBy(awardees.getCreatedBy());
        awardeesDTO.setCreatedDate(awardees.getCreatedDate());
        awardeesDTO.setUpdatedBy(awardees.getUpdatedBy());
        awardeesDTO.setUpdatedDate(awardees.getUpdatedDate());
        return awardeesDTO;
    }

    public static Awardees convertAwardeeDtoToAwardeeEntity(AwardeesDTO awardeesDTO) {
        Awardees awardees = new Awardees();
        awardees.setId(awardeesDTO.getId());
        if(Objects.nonNull(awardeesDTO.getEmployee())) {
            awardees.setEmployee(EmployeeSupport.convertEmployeeDtoToEmployeeEntity(awardeesDTO.getEmployee()));
        }
        awardees.setAward(AwardSupport.convertAwardDTOToAwardEntity(awardeesDTO.getAward()));
        awardees.setQuarter(QuarterSupport.convertQuarterDtoToQuarterEntity(awardeesDTO.getQuarter()));
        if(Objects.nonNull(awardeesDTO.getMonth())) {
            awardees.setMonth(MonthSupport.convertMonthDtoToMonthEntity(awardeesDTO.getMonth()));
        }
        awardees.setIsActive(awardeesDTO.getIsActive());
        awardees.setCreatedBy(awardeesDTO.getCreatedBy());
        awardees.setCreatedDate(awardeesDTO.getCreatedDate());
        awardees.setUpdatedBy(awardeesDTO.getUpdatedBy());
        awardees.setUpdatedDate(awardeesDTO.getUpdatedDate());
        return awardees;
    }

    public static Awardees convertAwardeeDtoToAwardeeEntity(AwardeesDTO awardeesDTO, String teamName) {
        Awardees awardees = new Awardees();
        awardees.setId(awardeesDTO.getId());
        awardees.setQuarter(QuarterSupport.convertQuarterDtoToQuarterEntity(awardeesDTO.getQuarter()));
        awardees.setIsActive(awardeesDTO.getIsActive());
        awardees.setCreatedBy(awardeesDTO.getCreatedBy());
        awardees.setCreatedDate(awardeesDTO.getCreatedDate());
        awardees.setUpdatedBy(awardeesDTO.getUpdatedBy());
        awardees.setUpdatedDate(awardeesDTO.getUpdatedDate());
        awardees.setTeamName(teamName);
        return awardees;
    }
}
