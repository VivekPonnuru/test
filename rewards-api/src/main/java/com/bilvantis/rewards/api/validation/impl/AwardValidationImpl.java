package com.bilvantis.rewards.api.validation.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.api.validation.AwardValidation;
import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.dao.data.repository.AwardRepository;
import com.bilvantis.rewards.data.model.AwardDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Objects;


@Service("awardValidationImpl")
@Slf4j
public class AwardValidationImpl  implements AwardValidation<AwardDTO, Long> {
    @Autowired
    private AwardRepository awardRepository;
    @Autowired
    private RewardsProperties rewardsProperties;

    /**
     * validating award by using awardName,frequencyId for any duplicates during creation
     * @param awardDTO AwardDTO
     */
    @Override
    public void validateAwardByNameAndFrequencyId(AwardDTO awardDTO) {
        try {
            //validating award by using awardName,frequencyId
            Award validateAward = awardRepository
                    .findByNameAndFrequency_Id(awardDTO.getName(),awardDTO.getFrequency().getId());
            //throwing the exception if the award record already exist with the same awardName,frequencyId
            if (Objects.nonNull(validateAward)) {
                throw new ApplicationException(rewardsProperties.getAwardAlreadyExist());
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardSaveFailed(), e);
        }

    }
}
