package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.AwardEmployeeTypesService;
import com.bilvantis.rewards.api.util.AwardEmployeeTypesSupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.api.validation.AwardEmployeeTypesValidation;
import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import com.bilvantis.rewards.dao.data.repository.AwardEmployeeTypesRepository;
import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.util.AwardEmployeeTypesSupport.*;


@Service("awardEmployeeTypesServiceImpl")
@Slf4j
public class AwardEmployeeTypesServiceImpl implements AwardEmployeeTypesService<AwardEmployeeTypesDTO, Long> {

    @Autowired
    private AwardEmployeeTypesRepository awardEmployeeTypesRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Autowired
    @Qualifier("awardEmployeeTypesValidationImpl")
    private AwardEmployeeTypesValidation<AwardEmployeeTypesDTO, Long> awardEmployeeTypesValidationImpl;

    /**
     * Retrieves a pageable list of AwardEmployeeTypes
     *
     * @param pageNumber PageNumber
     * @param size       Size
     * @return A Page  AwardEmployeeTypes
     */
    @Override
    public Page<AwardEmployeeTypesDTO> getAllAwardEmployeeTypes(Integer pageNumber, Integer size, Long eligibleEmployeeType, Long nomineeEmployeeType, Long awardId) {
        try {
            Page<AwardEmployeeTypes> awardEmployeeTypesPageable = findAwardEmployeeTypesByPageCriteria(pageNumber, size, eligibleEmployeeType, nomineeEmployeeType, awardId);
            if (CollectionUtils.isNotEmpty(awardEmployeeTypesPageable.getContent())) {
                List<AwardEmployeeTypesDTO> awardEmployeeTypesDTOList = awardEmployeeTypesPageable.getContent().stream()
                        .map(AwardEmployeeTypesSupport::convertAwardEmployeeTypesEntitytoAwardEmployeeTypesDTO)
                        .collect(Collectors.toList());
                return new PageImpl<>(awardEmployeeTypesDTOList, awardEmployeeTypesPageable.getPageable(),
                        awardEmployeeTypesPageable.getTotalElements());
            }
            throw new ApplicationException(rewardsProperties.getAwardEmployeeTypesNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }

    }

    /**
     * Retrieves an AwardEmployeeTypes
     *
     * @param id Id
     * @return An AwardEmployeeTypes
     */

    @Override
    public AwardEmployeeTypesDTO getAwardEmployeeTypesById(Long id) {
        try {
            if (Objects.nonNull(id)) {
                Optional<AwardEmployeeTypes> optionalAwardEmployeeTypes = awardEmployeeTypesRepository.findById(id);
                if (optionalAwardEmployeeTypes.isPresent()) {
                    return convertAwardEmployeeTypesEntitytoAwardEmployeeTypesDTO(optionalAwardEmployeeTypes.get());
                }
                throw new ApplicationException(String.format(rewardsProperties.getAwardEmployeeNotFound(), id));
            }
            throw new ApplicationException(String.format(rewardsProperties.getAwardEmployeeNotFound(), id));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Creates a new AwardEmployeeTypes
     *
     * @param awardEmployeeTypesDTO AwardEmployeeTypesDTO
     * @return A DTO AwardEmployeeTypes.
     */
    @Override
    public AwardEmployeeTypesDTO createAwardEmployeeTypes(AwardEmployeeTypesDTO awardEmployeeTypesDTO) {
        try {
            //validating awardEmployeeDTO by using award_id,eligibleEmployeeTypeId,nomineeEmployeeTypeId to avoid duplicate
            awardEmployeeTypesValidationImpl
                    .validatingAwardEmployeeTypeByAwardAndEligibleEmployeeTypeAndNomineeEmployeeType(awardEmployeeTypesDTO);

            AwardEmployeeTypes awardEmployeeTypes = convertAwardEmployeeTypesDTOToAwardEmployeeTypesEntity(awardEmployeeTypesDTO);
            return convertAwardEmployeeTypesEntitytoAwardEmployeeTypesDTO(awardEmployeeTypesRepository.save(awardEmployeeTypes));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardEmployeeTypeSaveFailed(), e);
        }
    }

    /**
     * Updates an existing AwardEmployeeTypes
     *
     * @param id                    Id
     * @param awardEmployeeTypesDTO AwardEmployeeTypesDTO
     * @return The updated AwardEmployeeTypesDTO
     */
    @Override
    public AwardEmployeeTypesDTO updateAwardEmployeeTypesById(Long id, AwardEmployeeTypesDTO awardEmployeeTypesDTO) {
        try {
            if (ObjectUtils.notEqual(id, awardEmployeeTypesDTO.getAward().getId())) {
                throw new ApplicationException(String.format(rewardsProperties.getAwardEmployeeTypeIdMismatch(), id, awardEmployeeTypesDTO.getId()));
            }
            Optional<AwardEmployeeTypes> optionalAwardEmployeeTypes = awardEmployeeTypesRepository.findById(id);
            if (optionalAwardEmployeeTypes.isPresent()) {
                AwardEmployeeTypes existingAwardEmployeeTypes = optionalAwardEmployeeTypes.get();
                updateAwardEmployeeTypesFromDto(existingAwardEmployeeTypes, awardEmployeeTypesDTO);
                return convertAwardEmployeeTypesEntitytoAwardEmployeeTypesDTO(awardEmployeeTypesRepository.save(existingAwardEmployeeTypes));
            }
            throw new ApplicationException(String.format(rewardsProperties.getAwardEmployeeTypesNotAvailable(), id));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Soft deletes an AwardEmployeeTypes
     *
     * @param id Id
     */
    @Override
    public void deleteAwardEmployeeTypesById(Long id) {
        try {
            Optional<AwardEmployeeTypes> awardEmployeeTypeOptional = awardEmployeeTypesRepository.findById(id);
            if (awardEmployeeTypeOptional.isPresent()) {
                AwardEmployeeTypes awardEmployeeTypes = awardEmployeeTypeOptional.get();
                awardEmployeeTypes.setIsActive(false);
                awardEmployeeTypesRepository.save(awardEmployeeTypes);
            } else {
                throw new ApplicationException(String.format(rewardsProperties.getAwardEmployeeTypesNotAvailable(), id));
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Retrieves a paginated list of AwardEmployeeTypes
     *
     * @param page                 Page
     * @param size                 Size
     * @param eligibleEmployeeType EligibleEmployeeType
     * @param nomineeEmployeeType  NomineeEmployeeType
     * @param awardId              AwardId
     * @return A Page containing AwardEmployeeTypes
     */
    private Page<AwardEmployeeTypes> findAwardEmployeeTypesByPageCriteria(Integer page, Integer size, Long eligibleEmployeeType, Long nomineeEmployeeType, Long awardId) {
        Page<AwardEmployeeTypes> awardEmployeeTypesPage = awardEmployeeTypesRepository.findAll(new Specification<AwardEmployeeTypes>() {
            @Override
            public Predicate toPredicate(Root<AwardEmployeeTypes> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();

                if (Objects.nonNull(eligibleEmployeeType)) {
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("eligibleEmployeeType").get("id"), eligibleEmployeeType)));
                }
                if (Objects.nonNull(nomineeEmployeeType)) {
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("nomineeEmployeeType").get("id"), nomineeEmployeeType)));
                }
                if (Objects.nonNull(awardId)) {
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("id"), awardId)));
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            }
        }, rewardsProperties.getPageRequest(page, size));
        awardEmployeeTypesPage.getTotalElements();
        awardEmployeeTypesPage.getTotalPages();
        return awardEmployeeTypesPage;

    }
}
