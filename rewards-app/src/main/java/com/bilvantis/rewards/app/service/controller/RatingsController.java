package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.RatingsService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.RatingsDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/ratings")
@Validated
public class RatingsController {

    @Autowired
    @Qualifier("ratingsServiceImpl")
    private RatingsService<RatingsDTO> ratingsService;


    @GetMapping
    public ResponseEntity<UserResponseDTO> getAllRatings() {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                ratingsService.getAllRatings(), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }


}
