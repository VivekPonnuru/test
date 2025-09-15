package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.LeadSurveyDTO;
import org.springframework.data.domain.Page;

import java.util.List;


public interface LeadSurveyService<I extends LeadSurveyDTO> {

    I createLeadSurvey(I leadSurveyDTO);

    I getLeadSurvey(Long employeeId);

    Page<I> getAllLeadSurveys(Integer pageNumber, Integer size, String searchTerm);
    List<I> getAllLeadSurveys();
}
