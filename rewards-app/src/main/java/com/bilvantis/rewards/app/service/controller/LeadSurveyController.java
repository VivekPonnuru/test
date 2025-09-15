package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.LeadSurveyService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.LeadSurveyExcelExport;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.RewardsRequestResponseBuilder;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.LeadSurveyDTO;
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
@RequestMapping(value = "/leadsurvey")
@Validated
public class LeadSurveyController {

    @Autowired
    @Qualifier("leadSurveyServiceImpl")
    private LeadSurveyService<LeadSurveyDTO> leadSurveyService;

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<RewardsResponseDTO> createLeadSurvey(@NotNull @Valid @RequestBody LeadSurveyDTO leadSurveyDTO) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(leadSurveyService.createLeadSurvey(leadSurveyDTO), null, null, null, null, RewardAppConstant.SUCCESS), HttpStatus.CREATED);

    }
   @GetMapping("/{employeeId}")
    public ResponseEntity<RewardsResponseDTO> fetchLeadSurveyByEmployeeId(@PathVariable @NotNull Long employeeId){
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(leadSurveyService.getLeadSurvey(employeeId), null, null, null, null, RewardAppConstant.SUCCESS),HttpStatus.OK);
   }
    @GetMapping("/exportLeadSurvey")
    public ResponseEntity<UserResponseDTO> fetchLeadSurveyFromDatabase(HttpServletResponse response
                                                                    ) throws IOException {


        List<LeadSurveyDTO> leadSurveyDTOS = leadSurveyService.getAllLeadSurveys();
       LeadSurveyExcelExport generator = new LeadSurveyExcelExport(leadSurveyDTOS, response);
        generator.fetchLeadSurveysFromDatabase();
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(leadSurveyDTOS,
                RewardAppConstant.SUCCESS, null), HttpStatus.OK);
    }

    @GetMapping("/by-page-criteria")
    public ResponseEntity<RewardsResponseDTO> getAllLeadSurveys(@RequestParam(required = false) Integer pageNumber,
                                                              @RequestParam(required = false) Integer size,
                                                              @RequestParam(required = false) String searchTerm) {
        Page<LeadSurveyDTO> leadSurveys = leadSurveyService.getAllLeadSurveys(pageNumber, size, searchTerm);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                leadSurveys.getContent(), leadSurveys.getPageable().getPageNumber(), leadSurveys.getPageable().getPageSize(),
                leadSurveys.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }
}
