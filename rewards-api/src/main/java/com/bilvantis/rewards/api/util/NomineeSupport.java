package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Nominee;
import com.bilvantis.rewards.data.model.NomineeDTO;

import java.util.Objects;

import static com.bilvantis.rewards.api.util.AwardSupport.convertAwardDTOToAwardEntity;
import static com.bilvantis.rewards.api.util.EmployeeSupport.convertEmployeeDtoToEmployeeEntity;

public class NomineeSupport {

    public static NomineeDTO convertNomineeEntityToNomineeDto(Nominee nominee) {

        NomineeDTO nomineeDTO = new NomineeDTO();

        nomineeDTO.setId(nominee.getId());
        nomineeDTO.setNomineeEmployee(EmployeeSupport.convertEmployeeEntityToEmployeeDto(
                nominee.getNomineeEmployee()));
        nomineeDTO.setNominatedByEmployee(EmployeeSupport.convertEmployeeEntityToEmployeeDto(
                nominee.getNominatedByEmployee()));
        nomineeDTO.setAward(AwardSupport.convertAwardEntityToAwardDTO(nominee.getAward()));
        nomineeDTO.setAverageRating(nominee.getAverageRating());
        nomineeDTO.setQuarter(QuarterSupport.convertQuarterEntityToQuarterDto(nominee.getQuarter()));
        if(Objects.nonNull(nominee.getMonth())) {
            nomineeDTO.setMonth(MonthSupport.convertMonthEntityToMonthDto(nominee.getMonth()));
        }
        nomineeDTO.setComments(nominee.getComments());
        nomineeDTO.setCreatedBy(nominee.getCreatedBy());
        nomineeDTO.setCreatedDate(nominee.getCreatedDate());
        nomineeDTO.setUpdatedBy(nominee.getUpdatedBy());
        nomineeDTO.setUpdatedDate(nominee.getUpdatedDate());
        nomineeDTO.setIsActive(nominee.getIsActive());

        return nomineeDTO;
    }

    public static Nominee convertNomineeDTOToNomineeEntity(NomineeDTO nomineeDTO) {
        Nominee nominee = new Nominee();
        nominee.setId(nomineeDTO.getId());
        nominee.setNomineeEmployee(convertEmployeeDtoToEmployeeEntity(nomineeDTO.getNomineeEmployee()));
        nominee.setNominatedByEmployee(convertEmployeeDtoToEmployeeEntity(nomineeDTO.getNominatedByEmployee()));
        nominee.setAward(convertAwardDTOToAwardEntity(nomineeDTO.getAward()));
        nominee.setAverageRating(nomineeDTO.getAverageRating());
        nominee.setQuarter(QuarterSupport.convertQuarterDtoToQuarterEntity(nomineeDTO.getQuarter()));
        if(Objects.nonNull(nomineeDTO.getMonth())) {
            nominee.setMonth(MonthSupport.convertMonthDtoToMonthEntity(nomineeDTO.getMonth()));
        }
        nominee.setComments(nomineeDTO.getComments());
        nominee.setCreatedBy(nomineeDTO.getCreatedBy());
        nominee.setCreatedDate(nomineeDTO.getCreatedDate());
        nominee.setUpdatedBy(nomineeDTO.getUpdatedBy());
        nominee.setUpdatedDate(nomineeDTO.getUpdatedDate());
        nominee.setIsActive(true);

        return nominee;
    }
}
