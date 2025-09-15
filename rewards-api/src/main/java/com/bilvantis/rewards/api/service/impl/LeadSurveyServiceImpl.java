package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.LeadSurveyService;
import com.bilvantis.rewards.api.util.LeadSurveySupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.LeadSurvey;
import com.bilvantis.rewards.dao.data.repository.LeadSurveyRepository;
import com.bilvantis.rewards.data.model.LeadSurveyDTO;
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

import static com.bilvantis.rewards.api.util.LeadSurveySupport.convertLeadSurveyDTOToLeadSurvey;
import static com.bilvantis.rewards.api.util.LeadSurveySupport.convertLeadSurveyToLeadSurveyDTO;
import static com.bilvantis.rewards.api.util.RewardsApiConstant.LEAD_SURVEY_ALREADY_EXIST;
import static com.bilvantis.rewards.api.util.RewardsApiConstant.LEAD_SURVEY_NOT_AVAILABLE;

@Service("leadSurveyServiceImpl")
@Slf4j
public class LeadSurveyServiceImpl implements LeadSurveyService<LeadSurveyDTO> {

    @Autowired
    private LeadSurveyRepository leadSurveyRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Override
    public LeadSurveyDTO createLeadSurvey(LeadSurveyDTO leadSurveyDTO) {
        try {
           if(leadSurveyRepository.existsByHalfYearly_IdAndEmployeeId_IdAndManagerId_Id(leadSurveyDTO.getHalfYearly().getId(),leadSurveyDTO.getEmployeeId().getId(),leadSurveyDTO.getManagerId().getId())) {
               throw new ApplicationException(LEAD_SURVEY_ALREADY_EXIST);
           }
            LeadSurvey leadSurvey = convertLeadSurveyDTOToLeadSurvey(leadSurveyDTO);
            return convertLeadSurveyToLeadSurveyDTO(leadSurveyRepository.save(leadSurvey));
            }
        catch (DataAccessException e) {
            log.error(LEAD_SURVEY_ALREADY_EXIST, this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName(), e);
            throw new ApplicationException(LEAD_SURVEY_ALREADY_EXIST, e);
        }

    }
    @Override
    public LeadSurveyDTO getLeadSurvey(Long employeeId) {
        try {
            if(leadSurveyRepository.existsByEmployeeId_Id(employeeId)) {
               return convertLeadSurveyToLeadSurveyDTO(leadSurveyRepository.findByEmployeeId_Id(employeeId));
            }

                throw new ApplicationException(LEAD_SURVEY_NOT_AVAILABLE);
        } catch (DataAccessException e) {
            log.error(LEAD_SURVEY_NOT_AVAILABLE, this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName(), e);
            throw new ApplicationException(LEAD_SURVEY_NOT_AVAILABLE, e);
        }
    }

    @Override
    public Page<LeadSurveyDTO> getAllLeadSurveys(Integer pageNumber, Integer size, String searchTerm) {
        try {
            Page<LeadSurvey> leadSurveyPageable = findLeadSurveyByPageCriteria(pageNumber, size, searchTerm);
            if (CollectionUtils.isNotEmpty(leadSurveyPageable.getContent())) {
                List<LeadSurveyDTO> leadSurveyDTOList = leadSurveyPageable.getContent().stream()
                        .map(LeadSurveySupport::convertLeadSurveyToLeadSurveyDTO)
                        .collect(Collectors.toList());
                return new PageImpl<>(leadSurveyDTOList, leadSurveyPageable.getPageable(),
                        leadSurveyPageable.getTotalElements());
            }
          throw new ResourceNotFoundException(rewardsProperties.getLeadSurveysNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e);
        }
    }

    @Override
    public List<LeadSurveyDTO> getAllLeadSurveys() {
        List<LeadSurvey> leadSurveyList = leadSurveyRepository.findAll();
         List<LeadSurveyDTO> leadSurveysList = leadSurveyList.stream()
                .map(LeadSurveySupport::convertLeadSurveyToLeadSurveyDTO)
                .collect(Collectors.toList());
        return leadSurveysList;
    }
    private Page<LeadSurvey> findLeadSurveyByPageCriteria(Integer pageNumber, Integer size, String searchTerm) {
        Page<LeadSurvey> pageLeadSurvey = leadSurveyRepository.findAll(new Specification<LeadSurvey>() {
            @Override
            public Predicate toPredicate(Root<LeadSurvey> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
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
        pageLeadSurvey.getTotalElements();
        pageLeadSurvey.getTotalPages();
        pageLeadSurvey.getContent();
        return pageLeadSurvey;
    }
}