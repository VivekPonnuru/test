package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.QuarterService;
import com.bilvantis.rewards.api.util.QuarterSupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Quarter;
import com.bilvantis.rewards.dao.data.repository.QuarterRepository;
import com.bilvantis.rewards.data.model.QuarterDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.service.RewardApiConstant.MONTHLY;

@Service("quarterServiceImpl")
@Slf4j
public class QuarterServiceImpl implements QuarterService<QuarterDTO, Long> {

    @Autowired
    private QuarterRepository quarterRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    /**
     * Retrieves a list of all quarters
     *
     * @return list of QuarterDTO
     */
    public List<QuarterDTO> getAllQuarters() {
        try {
            List<Quarter> quarters = quarterRepository.findAll();
            if (CollectionUtils.isNotEmpty(quarters)) {
                return quarters.stream()
                        .map(QuarterSupport::convertQuarterEntityToQuarterDto)
                        .collect(Collectors.toList());
            }
            throw new ApplicationException(rewardsProperties.getQuartersNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getQuartersNotAvailable(), e);
        }
    }

    /**
     * Retrieves a quarter
     *
     * @param id Id
     * @return The QuarterDTO
     */
    public QuarterDTO getQuarterById(Long id) {
        try {
            // Check if the quarter exists
            if (Objects.nonNull(id)) {
                Optional<Quarter> optionalQuarter = quarterRepository.findById(id);
                // Check if the quarter exists in case not exist throw quarter not found
                if (optionalQuarter.isPresent()) {
                    return QuarterSupport.convertQuarterEntityToQuarterDto(optionalQuarter.get());
                }
                throw new ApplicationException(String.format(rewardsProperties.getQuarterNotAvailableForId(), id));
            }
            throw new ApplicationException(String.format(rewardsProperties.getQuarterIdNotNull(), id));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getQuartersNotAvailable(), e);
        }
    }

    /**
     * This method is to create save the Quarter
     *
     * @param quarterDTO QuarterDTO
     * @return The QuarterDTO
     */
    public QuarterDTO createQuarter(QuarterDTO quarterDTO) {
        try {
            // Fetch existing active quarter
            Quarter activeQuarter = quarterRepository.findByIsActive(true);

            // Make existing active quarter inactive
            if (Objects.nonNull(activeQuarter)) {
                activeQuarter.setIsActive(false);
                quarterRepository.save(activeQuarter);
            }

            Quarter quarter = QuarterSupport.convertQuarterDtoToQuarterEntity(quarterDTO);
            return QuarterSupport.convertQuarterEntityToQuarterDto(quarterRepository.save(quarter));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getQuarterSaveFailed(), e);
        }
    }

    /**
     * Updates an existing quarter
     *
     * @param id Id
     * @param quarterDTO QuarterDTO
     * @return The QuarterDTO
     */
    public QuarterDTO updateQuarter(Long id, QuarterDTO quarterDTO) {
        try {
            // Check if the url id and payload id are both same or not
            if (ObjectUtils.notEqual(id, quarterDTO.getId())) {
                throw new ApplicationException(String.format(rewardsProperties.getQuarterIdMismatch(), id, quarterDTO.getId()));
            }
            // Fetch the existing quarter entity from the database
            Quarter existingQuarter = quarterRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(String.format(rewardsProperties.getQuartersNotAvailable())));
            QuarterSupport.updateQuarterFromDto(existingQuarter, quarterDTO);
            // Save the updated quarter entity
            return QuarterSupport.convertQuarterEntityToQuarterDto(quarterRepository.save(existingQuarter));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getQuarterSaveFailed(), e);
        }
    }

    /**
     * Soft deletes a quarter
     *
     * @param id Id
     */
    public void deleteQuarterById(Long id) {
        try {
            Optional<Quarter> quarterOpt = quarterRepository.findById(id);
            // Check if the quarter data exists or not
            if (quarterOpt.isPresent()) {
                Quarter quarter = quarterOpt.get();
                quarter.setIsActive(false);
                quarterRepository.save(quarter);
            } else {
                throw new ApplicationException(String.format(rewardsProperties.getQuartersNotAvailable(), id));
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Fetch Active Quarter
     *
     * @return QuarterDTO
     */
    public QuarterDTO fetchActiveQuarter() {
        try {
            // Fetch existing active quarter
            Quarter activeQuarter = quarterRepository.findByIsActive(true);

            // Make existing active quarter inactive
            if (Objects.nonNull(activeQuarter)) {
                return QuarterSupport.convertQuarterEntityToQuarterDto(activeQuarter);
            }
            throw new ResourceNotFoundException(rewardsProperties.getQuarterNotActive());

        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getQuarterNotActive(), e);
        }
    }

    @Override
    public Set<String> getAllYears() {
            List<Quarter> quarters = quarterRepository.findAll();
            return quarters.stream().map(Quarter::getYear).collect(Collectors.toSet());
    }

    @Override
    public List<QuarterDTO> getAllQuartersInThatYear(String year) {
        try {
            List<Quarter> quarters = quarterRepository.findByYearEquals(year);
            if (CollectionUtils.isNotEmpty(quarters)) {
                return quarters.stream()
                        .map(QuarterSupport::convertQuarterEntityToQuarterDto)
                        .collect(Collectors.toList());
            }
            throw new ApplicationException(rewardsProperties.getQuartersNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getQuartersNotAvailable(), e);
        }
    }
}
