package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.NomineeService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.*;
import com.bilvantis.rewards.data.model.NomineeDTO;
import com.bilvantis.rewards.data.model.ReportDTO;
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
@RequestMapping("/nominee")
@Validated
public class NomineeController {


    @Autowired
    @Qualifier("nomineeServiceImpl")
    private NomineeService<NomineeDTO, Long> nomineeService;

    @GetMapping
    public ResponseEntity<RewardsResponseDTO> getAllNominationsByAwardAndQuarterAndNominee(@RequestParam(
            required = false) Long awardId, @RequestParam(required = false) Long quarterId, @RequestParam(
            required = false) Long nomineeId, @RequestParam(required = false) Long monthId) {
        List<NomineeDTO> nomineeResponseDTOList = nomineeService
                .getAllNomineesForTheAwardAndQuarterAndNomineeAndMonth(awardId, quarterId, nomineeId, monthId);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                nomineeResponseDTOList, null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @GetMapping("/exportNominees")
    public ResponseEntity<UserResponseDTO> fetchNomineesFromDatabase(HttpServletResponse response, @RequestParam(
            required = false) Long awardId, @RequestParam(required = false) Long quarterId, @RequestParam(
                    required = false) Long monthId) throws IOException {

        List<NomineeDTO> nominees = nomineeService
                .getAllNomineesForTheAwardAndQuarterAndNomineeAndMonth(awardId, quarterId, null, monthId);
        NomineesExcelExport generator = new NomineesExcelExport(nominees, response);
        generator.fetchNomineesFromDatabase();
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(nominees, RewardAppConstant.SUCCESS,
                null), HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<NomineeDTO> createNominee(@NotNull @Valid @RequestBody NomineeDTO nomineeDTO) {
        return new ResponseEntity<>(nomineeService.createNominee(nomineeDTO), HttpStatus.CREATED);
    }

    @PostMapping("/report")
    public ResponseEntity<RewardsResponseDTO> getAllNomineesForReport(@RequestBody ReportDTO reportDTO) {
        Page<NomineeDTO> nominees = nomineeService.getAllNomineesForReport(reportDTO);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                nominees.getContent(), nominees.getPageable().getPageNumber(), nominees.getPageable().getPageSize(),
                nominees.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @PostMapping("/report/export")
    public ResponseEntity<RewardsResponseDTO> exportNomineesForReport(HttpServletResponse response,
                                                                      @RequestBody ReportDTO reportDTO) throws IOException {
        Page<NomineeDTO> nominees = nomineeService.getAllNomineesForReport(reportDTO);
        NomineesReportExcelExport generator = new NomineesReportExcelExport(nominees.getContent(), response);
        generator.generateExcel();
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                nominees.getContent(), nominees.getPageable().getPageNumber(), nominees.getPageable().getPageSize(),
                nominees.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

}
