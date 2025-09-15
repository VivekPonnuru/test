package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.FrequencyService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.FrequencyDTO;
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

@Validated
@RestController
@RequestMapping("/frequency")
public class FrequencyController {

    @Autowired
    @Qualifier("frequencyServiceImpl")
    private FrequencyService<FrequencyDTO, Long> frequencyService;

    @GetMapping
    public ResponseEntity<UserResponseDTO> getAllFrequencies() {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                frequencyService.getAllFrequencies(), RewardAppConstant.SUCCESS, null), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getFrequencyById(@PathVariable @NotNull Long id) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                frequencyService.getFrequencyById(id), RewardAppConstant.SUCCESS, null), HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<UserResponseDTO> createFrequency(@NotNull @Valid @RequestBody FrequencyDTO frequencyDTO) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                frequencyService.createFrequency(frequencyDTO), RewardAppConstant.SUCCESS, null), HttpStatus.CREATED);
    }

    @Validated(OnUpdate.class)
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateFrequency(@NotNull @PathVariable Long id, @NotNull @Valid @RequestBody FrequencyDTO frequencyDTO) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                frequencyService.updateFrequency(id, frequencyDTO), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public void deleteFrequencyById(@NotNull @PathVariable Long id) {
        frequencyService.deleteFrequency(id);
    }

}
