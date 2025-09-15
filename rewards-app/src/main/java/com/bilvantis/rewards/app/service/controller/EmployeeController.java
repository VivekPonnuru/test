package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.EmployeeService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.RewardsRequestResponseBuilder;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Validated
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    @Qualifier("employeeServiceImpl")
    private EmployeeService<EmployeeDTO, Long> employeeService;

    @GetMapping
    public ResponseEntity<RewardsResponseDTO> getAllEmployees(@RequestParam(required = false) Integer pageNumber,
                                                              @RequestParam(required = false) Integer size,
                                                              @RequestParam(required = false) String searchTerm) {
        Page<EmployeeDTO> employees = employeeService.getAllEmployees(pageNumber, size, searchTerm);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                employees.getContent(), employees.getPageable().getPageNumber(), employees.getPageable().getPageSize(),
                employees.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @GetMapping("/managerReportees/{id}")
    public ResponseEntity<RewardsResponseDTO> getManagersReportees(@NotNull @PathVariable Long id) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                employeeService.getManagersDirectAndIndirectReportees(id), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RewardsResponseDTO> getEmployee(@NotNull @PathVariable Long id) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                employeeService.getEmployeeById(id), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<RewardsResponseDTO> createEmployee(@NotNull @Valid @RequestBody EmployeeDTO employeeDTO) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                employeeService.createEmployee(employeeDTO), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.CREATED);
    }

    @Validated(OnUpdate.class)
    @PutMapping("/{id}")
    public ResponseEntity<RewardsResponseDTO> updateEmployee(
            @NotNull @PathVariable Long id, @NotNull @Valid @RequestBody EmployeeDTO employeeDTO) {
        EmployeeDTO updateEmployee = employeeService.updateEmployeeById(id, employeeDTO);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(updateEmployee, null, null, null,
                null, RewardAppConstant.SUCCESS), HttpStatus.OK);

    }

    @DeleteMapping("/{id}")
    public void deleteEmployee(@NotNull @PathVariable Long id) {
        employeeService.deleteEmployeeById(id);
    }

    @GetMapping("/eligible/awards")
    public ResponseEntity<RewardsResponseDTO> getEmployeeAwards(@RequestParam(required = true) Long id,
                                                                @RequestParam(required = true) Long quarterId,
                                                                @RequestParam(required = false) Long month) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                employeeService.getEmployeeAwardsById(id, quarterId, month), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @GetMapping("/potentialNominees")
    public ResponseEntity<RewardsResponseDTO> getPotentialNomineesByAwardId(@NotNull @RequestParam Long awardId, @NotNull @Valid @RequestParam Long employeeTypeId, @NotNull @Valid @RequestParam Long employeeId) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                employeeService.getAllPotentialNomineesByAwardId(awardId, employeeTypeId, employeeId), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @PostMapping("/upload-employees-data")
    public String importEmployeesExcelData(@RequestParam(name = "employeesData") MultipartFile multipartFile) {

        return employeeService.validateEmployeesExcelData(multipartFile);

    }

}
