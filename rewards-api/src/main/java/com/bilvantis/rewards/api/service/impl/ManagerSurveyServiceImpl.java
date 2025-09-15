package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.ManagerSurveyService;
import com.bilvantis.rewards.api.util.ManagerSurveySupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.ManagerSurvey;
import com.bilvantis.rewards.dao.data.repository.ManagerSurveyRepository;
import com.bilvantis.rewards.data.model.ManagerSurveyDTO;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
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
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.util.ManagerSurveySupport.convertManagerSurveyDTOToManagerSurvey;
import static com.bilvantis.rewards.api.util.ManagerSurveySupport.convertManagerSurveyToManagerSurveyDTO;
import static com.bilvantis.rewards.api.util.RewardsApiConstant.*;

@Service("managerSurveyServiceImpl")
@Slf4j
public class ManagerSurveyServiceImpl implements ManagerSurveyService<ManagerSurveyDTO> {

    @Autowired
    private ManagerSurveyRepository managerSurveyRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Override
    public ManagerSurveyDTO createManagerSurvey(ManagerSurveyDTO managerSurveyDTO) {
        try {
            if(managerSurveyRepository.existsByHalfYearly_IdAndEmployeeId_IdAndManagerId_Id(
                    managerSurveyDTO.getHalfYearly().getId(), managerSurveyDTO.getEmployeeId().getId(), managerSurveyDTO.getManagerId().getId())) {
                throw new ApplicationException(MANAGER_SURVEY_ALREADY_EXIST);
            }
            ManagerSurvey managerSurvey = convertManagerSurveyDTOToManagerSurvey(managerSurveyDTO);
            return convertManagerSurveyToManagerSurveyDTO(managerSurveyRepository.save(managerSurvey));
        } catch (DataAccessException e) {
            log.error(MANAGER_SURVEY_SAVE_ERROR_LOG, this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName(), e);
            throw new ApplicationException(String.format(MANAGER_SURVEY_SAVE_ERROR, e.getMessage()), e);
        }
    }

    @Override
    public ManagerSurveyDTO getManagerSurvey(Long employeeId) {
        try {
            if(managerSurveyRepository.existsByEmployeeId_Id(employeeId)) {
                return convertManagerSurveyToManagerSurveyDTO(managerSurveyRepository.findByEmployeeId_Id(employeeId));
            }
            throw new ApplicationException(MANAGER_SURVEY_NOT_AVAILABLE);
        } catch (DataAccessException e) {
            log.error(MANAGER_SURVEY_GET_ERROR_LOG, this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName(), e);
            throw new ApplicationException(String.format(MANAGER_SURVEY_GET_ERROR, e.getMessage()), e);
        }
    }

    @Override
    public Page<ManagerSurveyDTO> getAllManagerSurveys(Integer pageNumber, Integer size, String searchTerm) {
        try {
            Page<ManagerSurvey> managerSurveyPageable = findManagerSurveyByPageCriteria(pageNumber, size, searchTerm);
            if (CollectionUtils.isNotEmpty(managerSurveyPageable.getContent())) {
                List<ManagerSurveyDTO> managerSurveyDTOList = managerSurveyPageable.getContent().stream()
                        .map(ManagerSurveySupport::convertManagerSurveyToManagerSurveyDTO)
                        .collect(Collectors.toList());
                return new PageImpl<>(managerSurveyDTOList, managerSurveyPageable.getPageable(),
                        managerSurveyPageable.getTotalElements());
            }
            throw new ResourceNotFoundException(rewardsProperties.getManagerSurveysNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e);
        }
    }

    @Override
    public List<ManagerSurveyDTO> getAllManagerSurveys() {
        List<ManagerSurvey> managerSurveyList = managerSurveyRepository.findAll();
        List<ManagerSurveyDTO> managerSurveysList = managerSurveyList.stream()
                .map(ManagerSurveySupport::convertManagerSurveyToManagerSurveyDTO)
                .collect(Collectors.toList());
        return managerSurveysList;
    }

    private Page<ManagerSurvey> findManagerSurveyByPageCriteria(Integer pageNumber, Integer size, String searchTerm) {
        Page<ManagerSurvey> pageManagerSurvey = managerSurveyRepository.findAll(new Specification<ManagerSurvey>() {
            @Override
            public Predicate toPredicate(Root<ManagerSurvey> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();
                if (StringUtils.isNotBlank(searchTerm)) {
                    // Assuming searchTerm can be either firstName, lastName, or employeeId
                    predicates.add(criteriaBuilder.or(
                            criteriaBuilder.like(root.get("employeeId").get("firstName"), "%" + searchTerm + "%"),
                            criteriaBuilder.like(root.get("employeeId").get("lastName"), "%" + searchTerm + "%"),
                            criteriaBuilder.like(root.get("employeeId").get("employeeId"), "%" + searchTerm + "%")
                    ));
                }
                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            }
        }, rewardsProperties.getPageRequest(pageNumber, size));
        pageManagerSurvey.getTotalElements();
        pageManagerSurvey.getTotalPages();
        pageManagerSurvey.getContent();
        return pageManagerSurvey;
    }
}
