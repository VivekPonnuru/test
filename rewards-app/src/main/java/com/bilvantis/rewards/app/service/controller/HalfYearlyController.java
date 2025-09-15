package com.bilvantis.rewards.app.service.controller;


import com.bilvantis.rewards.api.service.HalfYearlyService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.HalfYearlyDTO;
import com.bilvantis.rewards.data.model.LeadSurveyDTO;
import com.bilvantis.rewards.data.util.OnCreate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/halfyearly")
@Validated
public class HalfYearlyController {

    @Autowired
    private HalfYearlyService halfYearlyService;

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<LeadSurveyDTO> createHalfYear(@NotNull @Valid @RequestBody HalfYearlyDTO halfYearlyDTO) {
        return new ResponseEntity(halfYearlyService.createHalfYearly(halfYearlyDTO), HttpStatus.CREATED);

    }

    @GetMapping
    public ResponseEntity<UserResponseDTO> getAllHalfYears(){
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                halfYearlyService.getAllHalfYears(), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

}
