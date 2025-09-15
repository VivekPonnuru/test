package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.AwardeesService;
import com.bilvantis.rewards.api.util.AwardeesSupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.dao.data.model.Awardees;
import com.bilvantis.rewards.dao.data.repository.AwardRepository;
import com.bilvantis.rewards.dao.data.repository.AwardeesRepository;
import com.bilvantis.rewards.dao.data.repository.QuarterRepository;
import com.bilvantis.rewards.data.model.AwardeesDTO;
import com.bilvantis.rewards.data.model.ReportDTO;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.service.RewardApiConstant.*;
import static com.bilvantis.rewards.api.util.AwardeesSupport.*;

@Service("awardeesServiceImpl")
@Slf4j
public class AwardeesServiceImpl implements AwardeesService<AwardeesDTO, Long> {

    @Autowired
    private AwardeesRepository awardeesRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Autowired
    private NomineeServiceImpl nomineeService;

    @Autowired
    private AwardRepository awardRepository;

    @Autowired
    private QuarterRepository quarterRepository;

    /**
     * Retrieves a paginated list of AwardeesDTO objects.
     *
     * @param pageNumber PageNumber
     * @param pageSize   PageSize
     * @return A Page object containing the paginated list of AwardeesDTO objects.
     */
    @Override
    public Page<AwardeesDTO> getAllAwardees(Integer pageNumber, Integer pageSize, String employeeId, Long awardId, Long quarterId, Long month) {
        try {
            Page<Awardees> awardeesPage = findAwardeesByPageCriteria(pageNumber, pageSize, employeeId, awardId, quarterId, month);
            // If content is available, map and convert it to AwardeesDTO objects and return a Page
            if (CollectionUtils.isNotEmpty(awardeesPage.getContent())) {
                    List<AwardeesDTO>  awardeesDTOList = awardeesPage.getContent().stream()
                            .map(AwardeesSupport::convertAwardeeEntityToAwardeeDto)
                            .collect(Collectors.toList());
                return new PageImpl<>(awardeesDTOList, awardeesPage.getPageable(),
                        awardeesPage.getTotalElements());
            }
            throw new ResourceNotFoundException(rewardsProperties.getAwardeesNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    @Override
    public Page<AwardeesDTO> getAllAwardees(ReportDTO reportDTO) {
        Page<Awardees> awardeesPage = awardeesRepository.findAll((Specification<Awardees>) (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("quarter").get("year"), reportDTO.getYear())));
            if (Objects.nonNull(reportDTO.getQuarterId())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("quarter").get("id"), reportDTO.getQuarterId())));
            }
            if (Objects.nonNull(reportDTO.getAwardId())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("id"), reportDTO.getAwardId())));
            }
            if (Objects.nonNull(reportDTO.getStartDate())){
                predicates.add(criteriaBuilder.and(criteriaBuilder.greaterThan(root.get("createdDate"), reportDTO.getStartDate())));
            }
            if (Objects.nonNull(reportDTO.getEndDate())){
                predicates.add(criteriaBuilder.and(criteriaBuilder.lessThan(root.get("createdDate"), reportDTO.getEndDate())));
            }
            if (StringUtils.equals(reportDTO.getData(), MONTHLY)){
                if (Objects.nonNull(reportDTO.getMonth())){
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("month").get("id"), reportDTO.getMonth())));
                }
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("frequency").get("name"),MONTHLY)));
            } else if(StringUtils.equals(reportDTO.getData(), QUARTERLY)) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("frequency").get("name"),QUARTERLY)));
            }
            if(Objects.nonNull(reportDTO.getEmployeeId())) {
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("employee").get("employeeId"), reportDTO.getEmployeeId())));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        }, rewardsProperties.getPageRequest(reportDTO.getPageNumber(), reportDTO.getPageSize()));

        if (CollectionUtils.isNotEmpty(awardeesPage.getContent())) {
            List<AwardeesDTO>  awardeesDTOList = awardeesPage.getContent().stream()
                    .map(AwardeesSupport::convertAwardeeEntityToAwardeeDto)
                    .collect(Collectors.toList());
            return new PageImpl<>(awardeesDTOList, awardeesPage.getPageable(),
                    awardeesPage.getTotalElements());
        }
        throw new ResourceNotFoundException(rewardsProperties.getAwardeesNotAvailable());
    }

    /**
     * Retrieves an Awardee
     *
     * @param id Id
     * @return AwardeesDTO
     */
    @Override
    public AwardeesDTO getAwardeeById(Long id) {
        try {
            // Check if the Awardee ID is not null
            if (Objects.nonNull(id)) {
                Optional<Awardees> optionalAwardee = awardeesRepository.findById(id);
                // Check if the Awardee exists in the database
                if (optionalAwardee.isPresent()) {
                    return convertAwardeeEntityToAwardeeDto(optionalAwardee.get());
                }
                throw new ApplicationException(String.format(rewardsProperties.getAwardeesNotAvailableForId(), id));
            }
            throw new ApplicationException(String.format(rewardsProperties.getAwardeeIdNotNull(), id));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardeesNotAvailable(), e);
        }
    }

    /**
     * Creates a new Awardee
     *
     * @param awardees List of awardeesDTO
     * @return List of savedAwardeesDTO
     */
    @Override
    public List<AwardeesDTO> createAwardee(List<AwardeesDTO> awardees) {
        try {

            // Convert AwardeesDTO to Awardees
            List<Awardees> awardeesList = awardees.stream()
                    .map(AwardeesSupport::convertAwardeeDtoToAwardeeEntity)
                    .collect(Collectors.toList());

            AtomicReference<Awardees> awardeesAtomicReference = new AtomicReference<>();
            boolean isAwardeeAvailable = awardeesList.stream().anyMatch(awardee -> {
                Awardees existingAwardee;
                if (awardee.getAward().getFrequency().getName().equalsIgnoreCase(MONTHLY)) {
                   existingAwardee = awardeesRepository.findByEmployeeAndAwardAndQuarterAndMonth(awardee.getEmployee(),
                           awardee.getAward(), awardee.getQuarter(), awardee.getMonth());
                    if (Objects.nonNull(existingAwardee)) {
                        awardeesAtomicReference.set(existingAwardee);
                        return true;
                    }
                    return false;
                } else {
                    existingAwardee = awardeesRepository.findByEmployeeAndAwardAndQuarter(awardee.getEmployee(),
                            awardee.getAward(), awardee.getQuarter());
                    if (Objects.nonNull(existingAwardee)) {
                        awardeesAtomicReference.set(existingAwardee);
                        return true;
                    }
                    return false;
                }
            });

            if (isAwardeeAvailable) {
                if(awardeesAtomicReference.get().getAward().getFrequency().getName().equalsIgnoreCase(MONTHLY)) {
                    throw new ApplicationException(String.format(rewardsProperties.getAwardeeAlreadyNominated(),
                            awardeesAtomicReference.get().getEmployee().getFirstName(), awardeesAtomicReference.get().getAward().getName(),
                            awardeesAtomicReference.get().getMonth().getName()));
                } else {
                    throw new ApplicationException(String.format(rewardsProperties.getAwardeeAlreadyNominated(),
                            awardeesAtomicReference.get().getEmployee().getFirstName(), awardeesAtomicReference.get().getAward().getName(),
                            awardeesAtomicReference.get().getQuarter().getName()));
                }
            }

            awardeesList.forEach(awardee -> nomineeService.updateNomineeStatusToFalse(awardee.getAward().getId(),
                    awardee.getQuarter().getId(), awardee.getEmployee().getId()));
            // Save list of Awardees
            Iterable<Awardees> savedAwardees = awardeesRepository.saveAll(awardeesList);
            List<AwardeesDTO> listAwardeesDto = new ArrayList<>();
            savedAwardees.forEach(awardee -> listAwardeesDto.add(convertAwardeeEntityToAwardeeDto(awardee)));

            // Return savedAwardees
            if (CollectionUtils.isNotEmpty(listAwardeesDto)) {
                return listAwardeesDto;
            }

            // Return emptyList
            return Collections.emptyList();
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardeesSaveFailed(), e);
        }
    }

    /**
     * Updates an existing Awardee
     *
     * @param id          Id
     * @param awardeesDTO AwardeesDTO
     * @return AwardeesDTO
     */
    @Override
    public AwardeesDTO updateAwardee(Long id, AwardeesDTO awardeesDTO) {
        try {
            // Check if the URL ID and payload ID match
            if (ObjectUtils.notEqual(id, awardeesDTO.getId())) {
                throw new ApplicationException(String.format(rewardsProperties.getAwardeeIdMismatch(), id, awardeesDTO.getId()));
            }
            Awardees existingAwardee = awardeesRepository.findById(id)
                    .orElseThrow(() -> new ApplicationException(String.format(rewardsProperties.getAwardeesNotAvailable())));
            updateAwardeeFromDto(existingAwardee, awardeesDTO);
            return convertAwardeeEntityToAwardeeDto(awardeesRepository.save(existingAwardee));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardeeSaveFailed(), e);
        }
    }

    /**
     * Soft deletes an Awardee
     *
     * @param id Id
     */
    @Override
    public void deleteAwardees(Long id) {
        try {
            Optional<Awardees> optionalAwardees = awardeesRepository.findById(id);
            if (optionalAwardees.isPresent()) {
                Awardees awardee = optionalAwardees.get();
                awardee.setIsActive(false);
                awardeesRepository.save(awardee);
            } else {
                throw new ApplicationException(String.format(rewardsProperties.getAwardeesNotAvailable(), id));
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getAwardeesNotAvailable(), e);
        }
    }

    @Override
    public List<AwardeesDTO> fetchAwardeesFromDatabase(Long awardId, Long quarterId, Integer month) {
        List<AwardeesDTO> awardeesList = awardeesRepository.findAll(new Specification<Awardees>() {
            @Override
            public Predicate toPredicate(Root<Awardees> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("quarter").get("id"), quarterId)));
                if (Objects.nonNull(awardId)) {
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("id"), awardId)));
                }
                if (Objects.nonNull(month)){
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("month").get("id"), month)));
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("frequency").get("name"),MONTHLY)));
                }
                else{
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("frequency").get("name"),QUARTERLY)));
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            }
        }).stream().map(AwardeesSupport::convertAwardeeEntityToAwardeeDto).toList();

        return awardeesList;
    }

    @Override
    public AwardeesDTO createAwardeeWithTeamName(AwardeesDTO awardeesDTO) {
        Award awardByName = awardRepository.findByName(BEST_TEAM);
        Awardees awardees = convertAwardeeDtoToAwardeeEntity(awardeesDTO, awardeesDTO.getTeamName());
        awardees.setAward(awardByName);
        return convertAwardeeEntityToAwardeeDto(awardeesRepository.save(awardees));
    }

    /**
     * Retrieves a page of Awardees based on the specified criteria.
     *
     * @param page       Page
     * @param size       Size
     * @param employeeId EmployeeId
     * @param awardId    AwardId
     * @param quarterId  QuarterId
     * @return A Page of Awardees
     */

    private Page<Awardees> findAwardeesByPageCriteria(Integer page, Integer size, String employeeId, Long awardId, Long quarterId,Long month) {
        Page<Awardees> pageAwardee = awardeesRepository.findAll(new Specification<Awardees>() {

            @Override
            public Predicate toPredicate(Root<Awardees> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("quarter").get("id"), quarterId)));
                // Check if the 'employeeId' criteria is provided and not blank.
                if (StringUtils.isNotBlank(employeeId)) {
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("employee").get("employeeId"), employeeId)));
                }
                // Check if the 'awardId' criteria is provided and not null.
                if (Objects.nonNull(awardId)) {
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("id"), awardId)));
                }
                if (Objects.nonNull(month)){
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("month").get("id"), month)));
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("frequency").get("name"),MONTHLY)));
                }
                else{
                    predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.join("award").get("frequency").get("name"),QUARTERLY)));
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            }
        }, rewardsProperties.getPageRequest(page, size));
        pageAwardee.getTotalPages();
        pageAwardee.getTotalPages();
        return pageAwardee;
    }


}
