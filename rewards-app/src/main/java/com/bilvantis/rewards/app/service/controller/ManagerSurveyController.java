package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.ManagerSurveyService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.ManagerSurveyExcelExport;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.RewardsRequestResponseBuilder;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.ManagerSurveyDTO;
import com.bilvantis.rewards.data.util.OnCreate;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping(value = "/managerSurvey")
@Validated
public class ManagerSurveyController {

    @Autowired
    @Qualifier("managerSurveyServiceImpl")
    private ManagerSurveyService<ManagerSurveyDTO> managerSurveyService;

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<RewardsResponseDTO> createManagerSurvey(@NotNull @Valid @RequestBody ManagerSurveyDTO managerSurveyDTO) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(managerSurveyService.createManagerSurvey(managerSurveyDTO),null, null, null, null, RewardAppConstant.SUCCESS), HttpStatus.CREATED);

    }

    @GetMapping("/{employeeId}")
    public ResponseEntity<RewardsResponseDTO> fetchManagerSurveyByEmployeeId(@PathVariable @NotNull Long employeeId){
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(managerSurveyService.getManagerSurvey(employeeId),null, null, null, null, RewardAppConstant.SUCCESS), HttpStatus.OK);
    }

    @GetMapping("/exportManagerSurvey")
    public ResponseEntity<UserResponseDTO> fetchManagerSurveyFromDatabase(HttpServletResponse response) throws IOException {

        List<ManagerSurveyDTO> managerSurveys = managerSurveyService.getAllManagerSurveys();
        ManagerSurveyExcelExport generator = new ManagerSurveyExcelExport(managerSurveys, response);
        generator.fetchLeadSurveysFromDatabase();
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(managerSurveys,
                RewardAppConstant.SUCCESS, null), HttpStatus.OK);
    }

    @GetMapping("/by-page-criteria")
    public ResponseEntity<RewardsResponseDTO> getAllManagerSurveys(@RequestParam(required = false) Integer pageNumber,
                                                                @RequestParam(required = false) Integer size,
                                                                @RequestParam(required = false) String searchTerm) {
        Page<ManagerSurveyDTO> managerSurveys = managerSurveyService.getAllManagerSurveys(pageNumber, size, searchTerm);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                managerSurveys.getContent(), managerSurveys.getPageable().getPageNumber(), managerSurveys.getPageable().getPageSize(),
                managerSurveys.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }
}
