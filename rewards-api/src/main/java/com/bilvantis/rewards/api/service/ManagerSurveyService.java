package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.ManagerSurveyDTO;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ManagerSurveyService <I extends ManagerSurveyDTO> {

    I createManagerSurvey(I managerSurveyDTO);

    I getManagerSurvey(Long employeeId);

    Page<I> getAllManagerSurveys(Integer pageNumber, Integer size, String searchTerm);

    List<I> getAllManagerSurveys();

}
