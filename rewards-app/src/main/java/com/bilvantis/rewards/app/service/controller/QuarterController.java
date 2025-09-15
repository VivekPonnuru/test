package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.QuarterService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.QuarterDTO;
import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping(value = "/quarter")
@Validated
public class QuarterController {

    @Autowired
    @Qualifier("quarterServiceImpl")
    private QuarterService<QuarterDTO, Long> quarterService;

    @GetMapping
    public ResponseEntity<UserResponseDTO> getAllQuarters() {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                quarterService.getAllQuarters(), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getQuarterById(@PathVariable Long id) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                quarterService.getQuarterById(id), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<QuarterDTO> createQuarter(@NotNull @Valid @RequestBody QuarterDTO quarterDTO) {
        return new ResponseEntity<>(quarterService.createQuarter(quarterDTO), HttpStatus.CREATED);
    }

    @Validated(OnUpdate.class)
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateQuarter(@NotNull @PathVariable Long id, @NotNull @Valid @RequestBody QuarterDTO quarterDTO) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                quarterService.updateQuarter(id, quarterDTO), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public void deleteQuarterById(@NotNull @PathVariable Long id) {
        quarterService.deleteQuarterById(id);
    }

    @GetMapping("/years")
    public ResponseEntity<UserResponseDTO> getAllYears() {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(quarterService.getAllYears()
                , RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @GetMapping("/year/{year}")
    public ResponseEntity<UserResponseDTO> getAllQuartersInThatYear(@NotNull @PathVariable String year) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                quarterService.getAllQuartersInThatYear(year), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }
}
