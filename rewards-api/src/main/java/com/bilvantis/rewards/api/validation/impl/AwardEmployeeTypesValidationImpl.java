package com.bilvantis.rewards.api.validation.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.api.validation.AwardEmployeeTypesValidation;
import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import com.bilvantis.rewards.dao.data.repository.AwardEmployeeTypesRepository;
import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service("awardEmployeeTypesValidationImpl")
@Slf4j
public class AwardEmployeeTypesValidationImpl implements AwardEmployeeTypesValidation<AwardEmployeeTypesDTO, Long> {
    @Autowired
    private AwardEmployeeTypesRepository awardEmployeeTypesRepository;
    @Autowired
    private RewardsProperties rewardsProperties;

    /**
     * validating awardEmployeeDTO by using award_id,eligibleEmployeeTypeId,nomineeEmployeeTypeId for any duplicates during creation
     *
     * @param awardEmployeeTypesDTO
     */

    @Override
    public void validatingAwardEmployeeTypeByAwardAndEligibleEmployeeTypeAndNomineeEmployeeType(AwardEmployeeTypesDTO awardEmployeeTypesDTO) {

        try {
            //validating awardEmployeeDTO by using award_id,eligibleEmployeeTypeId,nomineeEmployeeTypeId
            AwardEmployeeTypes validateAwardEmployeetypes = awardEmployeeTypesRepository
                    .findByAward_IdAndEligibleEmployeeType_IdAndNomineeEmployeeType_Id(awardEmployeeTypesDTO.getAward().getId(),
                            awardEmployeeTypesDTO.getEligibleEmployeeType().getId(), awardEmployeeTypesDTO.getNomineeEmployeeType().getId());
            //throwing the exception if the awardEmployeeType record already exist with the same award_id,eligibleEmployeeTypeId,nomineeEmployeeTypeId
            if (Objects.nonNull(validateAwardEmployeetypes)) {
                throw new ApplicationException(rewardsProperties.getAwardEmployeeTypesAlreadyExist());
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardEmployeeTypeSaveFailed(), e);
        }

    }
}
