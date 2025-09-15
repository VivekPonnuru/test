package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.NomineeService;
import com.bilvantis.rewards.api.util.NomineeSupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import com.bilvantis.rewards.dao.data.model.Nominee;
import com.bilvantis.rewards.dao.data.repository.AwardEmployeeTypesRepository;
import com.bilvantis.rewards.dao.data.repository.NomineeRepository;
import com.bilvantis.rewards.data.model.AwardDTO;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.model.NomineeDTO;
import com.bilvantis.rewards.data.model.ReportDTO;
import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.service.RewardApiConstant.MONTHLY;
import static com.bilvantis.rewards.api.service.RewardApiConstant.QUARTERLY;
import static com.bilvantis.rewards.api.util.AwardEmployeeTypesSupport.fetchNominatedByEmployeeTypeIds;
import static com.bilvantis.rewards.api.util.AwardEmployeeTypesSupport.fetchNomineeEmployeeTypeIds;
import static com.bilvantis.rewards.api.util.NomineeSupport.convertNomineeDTOToNomineeEntity;
import static com.bilvantis.rewards.api.util.NomineeSupport.convertNomineeEntityToNomineeDto;
import static com.bilvantis.rewards.api.util.RewardsUtils.checkForMonthlyAward;

@Service("nomineeServiceImpl")
@Slf4j
public class NomineeServiceImpl implements NomineeService<NomineeDTO, Long> {

    @Autowired
    private NomineeRepository nomineeRepository;

    @Autowired
    private AwardEmployeeTypesRepository awardEmployeeTypesRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    /**
     * Retrieves a list of nominees
     *
     * @param awardId   AwardId
     * @param quarterId quarterId
     * @param nomineeId NomineeId (Optional)
     * @return A list of NomineeResponseDTO
     */

    @Override
    public List<NomineeDTO> getAllNomineesForTheAwardAndQuarterAndNomineeAndMonth(Long awardId, Long quarterId,
                                                                                  Long nomineeId, Long monthId) {

        List<NomineeDTO> nominees = nomineeRepository.findAll((Specification<Nominee>) (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.get("isActive"), true)));
            if (Objects.nonNull(quarterId)) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("quarter")
                        .get("id"), quarterId)));
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award")
                        .get("frequency").get("name"), "Quarterly")));
            }
            if (Objects.nonNull(monthId)) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("month")
                        .get("id"), monthId)));
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award")
                        .get("frequency").get("name"), "Monthly")));
            }
            if (Objects.nonNull(awardId)) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award")
                        .get("id"), awardId)));
            }
            if (Objects.nonNull(nomineeId)) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("nomineeEmployee")
                        .get("id"), nomineeId)));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        }).stream().map(NomineeSupport::convertNomineeEntityToNomineeDto).toList();

        return nominees;
    }

    /**
     * Creates a new nominee
     *
     * @param nomineeDTO NomineeDTO
     * @return A NomineeDTO
     */
    @Override
    public NomineeDTO createNominee(NomineeDTO nomineeDTO) {

        AwardDTO award = nomineeDTO.getAward();
        EmployeeDTO nomineeEmployee = nomineeDTO.getNomineeEmployee();
        EmployeeDTO nominatedByEmployee = nomineeDTO.getNominatedByEmployee();

        try {
            List<AwardEmployeeTypes> awardEmployeeTypes = awardEmployeeTypesRepository.findAllByAward_Id(award.getId());

            List<Long> awardNominatedByEmployeeTypes = fetchNominatedByEmployeeTypeIds(awardEmployeeTypes);

            List<Long> awardNomineeEmployeeTypes = fetchNomineeEmployeeTypeIds(awardEmployeeTypes);

            //Check if the user is eligible to nominate for this award
            if (awardNominatedByEmployeeTypes.contains(nominatedByEmployee.getEmployeeType().getId())) {
                //Check if the user already nominated for the award
                Nominee nominee = nomineeRepository
                        .findFirstByAward_IdAndQuarter_IdAndNominatedByEmployee_IdOrderByCreatedDateDesc(
                        award.getId(), nomineeDTO.getQuarter().getId(), nominatedByEmployee.getId());
                if (Objects.nonNull(nominee) && checkForMonthlyAward(nominee, nomineeDTO.getMonth())) {
                    throw new ApplicationException(rewardsProperties.getAlreadyNominated());
                } else {
                    //Check if the employee that user is trying to nominate, is eligible for that award
                    if (awardNomineeEmployeeTypes.contains(nomineeEmployee.getEmployeeType().getId())) {
                        Nominee createdNominee = convertNomineeDTOToNomineeEntity(nomineeDTO);
                        nomineeRepository.save(createdNominee);
                        return convertNomineeEntityToNomineeDto(createdNominee);
                    } else {
                        throw new ApplicationException(rewardsProperties.getNomineeNotEligible());
                    }
                }

            }
            throw new ApplicationException(rewardsProperties.getNominatedByNotEligible());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass()
                    .getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getNomineeSaveFailed(), e);
        }
    }

    public void updateNomineeStatusToFalse(Long awardId, Long quarterId, Long nomineeId) {
        List<Nominee> nominees = nomineeRepository.findAllByAward_IdAndQuarter_IdAndNomineeEmployee_IdAndIsActive(
                awardId, quarterId, nomineeId, true);
        nominees.forEach(nominee -> nominee.setIsActive(false));

        nomineeRepository.saveAll(nominees);
    }

    @Override
    public Page<NomineeDTO> getAllNomineesForReport(ReportDTO reportDTO) {
        Page<Nominee> nomineePage = nomineeRepository.findAll((Specification<Nominee>) (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.get("isActive"), true)));
            predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("quarter").get("year"), reportDTO.getYear())));
            if (Objects.nonNull(reportDTO.getQuarterId())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("quarter").get("id"), reportDTO.getQuarterId())));
            }
            if (Objects.nonNull(reportDTO.getAwardId())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award")
                        .get("id"), reportDTO.getAwardId())));
            }
            if (Objects.nonNull(reportDTO.getStartDate())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.greaterThan(root.get(
                        "createdDate"), reportDTO.getStartDate())));
            }
            if (Objects.nonNull(reportDTO.getEndDate())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.lessThan(root.get(
                        "createdDate"), reportDTO.getEndDate())));
            }
            if (StringUtils.equals(reportDTO.getData(), MONTHLY)) {
                if (Objects.nonNull(reportDTO.getMonth())) {
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("month")
                            .get("id"), reportDTO.getMonth())));
                }
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award")
                        .get("frequency").get("name"), MONTHLY)));
            } else if (StringUtils.equals(reportDTO.getData(), QUARTERLY)) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award")
                        .get("frequency").get("name"), QUARTERLY)));
            }
            if(Objects.nonNull(reportDTO.getEmployeeId())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("nomineeEmployee")
                        .get("id"), reportDTO.getEmployeeId())));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        }, rewardsProperties.getPageRequest(reportDTO.getPageNumber(), reportDTO.getPageSize()));

        if (CollectionUtils.isNotEmpty(nomineePage.getContent())) {
            List<NomineeDTO> nomineeDTOList = nomineePage.getContent().stream()
                    .map(NomineeSupport::convertNomineeEntityToNomineeDto)
                    .collect(Collectors.toList());
            return new PageImpl<>(nomineeDTOList, nomineePage.getPageable(),
                    nomineePage.getTotalElements());
        }
        throw new ResourceNotFoundException(rewardsProperties.getNomineesNotAvailable());
    }
}
