package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.AwardService;
import com.bilvantis.rewards.api.util.AwardSupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.api.validation.AwardValidation;
import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.dao.data.repository.AwardRepository;
import com.bilvantis.rewards.data.model.AwardDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.util.AwardSupport.*;


@Service("awardServiceImpl")
@Slf4j
public class AwardServiceImpl implements AwardService<AwardDTO, Long> {

    @Autowired
    private AwardRepository awardRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Autowired
    @Qualifier("awardValidationImpl")
    private AwardValidation<AwardDTO, Long> awardValidationImpl;

    /**
     * Retrieves a paginated list of AwardDTO objects.
     *
     * @param pageNumber PageNumber
     * @param pageSize   PageSize
     * @return A Page object containing the paginated list of AwardDTO.
     */
    @Override
    public Page<AwardDTO> getAllAwards(Integer pageNumber, Integer pageSize) {

        try {
            Page<Award> awardsPageable = awardRepository.findAll(rewardsProperties.getPageRequest(pageNumber, pageSize));
            // If content is available, map and convert it to AwardDTO objects and return a Page
            if (CollectionUtils.isNotEmpty(awardsPageable.getContent())) {
                List<AwardDTO> awardsList = awardsPageable.getContent().stream()
                        .map(AwardSupport::convertAwardEntityToAwardDTO)
                        .collect(Collectors.toList());
                return new PageImpl<>(awardsList, awardsPageable.getPageable(),
                        awardsPageable.getTotalElements());
            }
            throw new ApplicationException(rewardsProperties.getAwardNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Retrieves a Award
     *
     * @param id Id
     * @return The AwardDTO
     */
    @Override
    public AwardDTO getAwardById(Long id) {
        try {
            Optional<Award> optionalAward = awardRepository.findById(id);
            // Check if the award exists in the database
            if (optionalAward.isPresent()) {
                return convertAwardEntityToAwardDTO(optionalAward.get());
            }
            throw new ApplicationException(String.format(rewardsProperties.getAwardNotFound(), id));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Creates a new Award
     *
     * @param awardDTO AwardDTO
     * @return The AwardDTO
     */
    @Override
    public AwardDTO createAward(AwardDTO awardDTO) {
        try {
            //validating the award wih name and frequencyId.
            awardValidationImpl.validateAwardByNameAndFrequencyId(awardDTO);
            Award award = convertAwardDTOToAwardEntity(awardDTO);
                return AwardSupport.convertAwardEntityToAwardDTO(awardRepository.save(award));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardSaveFailed(), e);
        }
    }

    /**
     * Updates an existing award
     *
     * @param id Id
     * @param awardDTO AwardDTO
     * @return The AwardDTO
     */
    @Override
    public AwardDTO updateAwardById(Long id, AwardDTO awardDTO) {
        try {
            // Check if the URL ID and payload ID match
            if (ObjectUtils.notEqual(id,awardDTO.getId())) {
                throw new ApplicationException(String.format(rewardsProperties.getAwardIdMismatch(), id, awardDTO.getId()));
            }
            Optional<Award> optionalAward = awardRepository.findById(id);
            if (optionalAward.isPresent()) {
                Award existingAward = optionalAward.get();
                updateAwardFromDto(existingAward, awardDTO);
                return AwardSupport.convertAwardEntityToAwardDTO(awardRepository.save(existingAward));
            }
            throw new ApplicationException(String.format(rewardsProperties.getAwardNotAvailable(), id));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Soft deletes a award by its unique identifier.
     *
     * @param id The unique identifier of the award to be soft-deleted..
     */
    @Override
    public void deleteAwardById(Long id) {
        try {
            Optional<Award> awardOptional = awardRepository.findById(id);
            // Check if the award data exists in the database
            if (awardOptional.isPresent()) {
                Award award = awardOptional.get();
                award.setIsActive(false);
                awardRepository.save(award);
            } else {
                throw new ApplicationException(String.format(rewardsProperties.getAwardNotAvailable(), id));
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }


}
