package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.MonthService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.MonthDTO;
import com.bilvantis.rewards.data.util.OnCreate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/month")
@Validated
public class MonthController {

    @Autowired
    @Qualifier("monthServiceImpl")
    private MonthService<MonthDTO, Long> monthService;

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<MonthDTO> createMonth(@NotNull @Valid @RequestBody MonthDTO monthDTO){
        return new ResponseEntity<>(monthService.createMonth(monthDTO), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<UserResponseDTO> getAllMonths(){
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                monthService.getAllMonths(), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @PutMapping("/update")
    public ResponseEntity<UserResponseDTO> updateMonth(@NotNull @Valid @RequestBody MonthDTO monthDTO){
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                monthService.updateMonth(monthDTO), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }
    @GetMapping("/activemonth")
    public ResponseEntity<UserResponseDTO> getActiveMonth(){
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                monthService.fetchActiveMonth(), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }
}
