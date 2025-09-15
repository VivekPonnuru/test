package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.AwardeesService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.*;
import com.bilvantis.rewards.data.model.AwardeesDTO;
import com.bilvantis.rewards.data.model.ReportDTO;
import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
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

@Validated
@RestController
@RequestMapping("/awardees")
public class AwardeesController {

    @Autowired
    @Qualifier("awardeesServiceImpl")
    private AwardeesService<AwardeesDTO, Long> awardeesService;


    @GetMapping
    public ResponseEntity<RewardsResponseDTO> getAllAwardees(@RequestParam(required = false) Integer pageNumber,
                                                             @RequestParam(required = false) Integer size,
                                                             @RequestParam(required = false) String employeeId,
                                                             @RequestParam(required = false) Long awardId,
                                                             @RequestParam(required = true) Long quarterId,
                                                             @RequestParam(required = false) Long month) {
        Page<AwardeesDTO> awardees = awardeesService.getAllAwardees(pageNumber, size, employeeId, awardId,
                quarterId, month);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                awardees.getContent(), awardees.getPageable().getPageNumber(), awardees.getPageable().getPageSize(),
                awardees.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }
    @PostMapping("/report")
    public ResponseEntity<RewardsResponseDTO> getAllAwardees(@RequestBody ReportDTO reportDTO) {
        Page<AwardeesDTO> awardees = awardeesService.getAllAwardees(reportDTO);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                awardees.getContent(), awardees.getPageable().getPageNumber(), awardees.getPageable().getPageSize(),
                awardees.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }
    @GetMapping("/exportAwardees")
    public ResponseEntity<UserResponseDTO> fetchAwardeesFromDatabase(HttpServletResponse response,
                                                                     @RequestParam(required = false) Long awardId,
                                                                     @RequestParam(required = false) Long quarterId,
                                                                     @RequestParam(required = false) Integer month) throws IOException {


        List<AwardeesDTO> awardees = awardeesService.fetchAwardeesFromDatabase(awardId, quarterId, month);
        AwardeesExcelExport generator = new AwardeesExcelExport(awardees, response);
        generator.fetchAwardeesFromDatabase();
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(awardees,
                RewardAppConstant.SUCCESS, null), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getAwardeeById(@PathVariable @NotNull Long id) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                awardeesService.getAwardeeById(id), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<List<AwardeesDTO>> createAwardee
            (@NotNull @Valid @RequestBody List<AwardeesDTO> awardees) {
        return new ResponseEntity<>(awardeesService.createAwardee(awardees), HttpStatus.CREATED);
    }
    @Validated(OnCreate.class)
    @PostMapping("/awardeeWithTeamName")
    public ResponseEntity<AwardeesDTO> createAwardeeWithTeamName(@NotNull @Valid @RequestBody AwardeesDTO awardeesDTO){
       return new ResponseEntity<>(awardeesService.createAwardeeWithTeamName(awardeesDTO), HttpStatus.CREATED);
    }
    @Validated(OnUpdate.class)
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateAwardee
            (@NotNull @PathVariable Long id, @NotNull @Valid @RequestBody AwardeesDTO awardeesDTO) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                awardeesService.updateAwardee(id, awardeesDTO), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public void deleteAwardeeById(@NotNull @PathVariable Long id) {
        awardeesService.deleteAwardees(id);
    }

    @PostMapping("/report/export")
    public ResponseEntity<RewardsResponseDTO> exportAwardeesForReport(HttpServletResponse response,
                                                                      @RequestBody ReportDTO reportDTO) throws IOException {
        Page<AwardeesDTO> awardees = awardeesService.getAllAwardees(reportDTO);
        AwardeesReportExcelExport generator = new AwardeesReportExcelExport(awardees.getContent(), response);
        generator.generateExcel();
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                awardees.getContent(), awardees.getPageable().getPageNumber(), awardees.getPageable().getPageSize(),
                awardees.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }
}
