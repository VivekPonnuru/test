package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.AwardEmployeeTypesService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.RewardsRequestResponseBuilder;
import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;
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

@RestController
@RequestMapping("/award-employee-type")
@Validated
public class AwardEmployeeTypesController {

    @Autowired
    @Qualifier("awardEmployeeTypesServiceImpl")
    private AwardEmployeeTypesService<AwardEmployeeTypesDTO, Long> awardEmployeeTypesService;

    @GetMapping
    public ResponseEntity<RewardsResponseDTO> getAllAwardEmployeeTypes(@RequestParam(required = false) Integer pageNumber,
                                                                       @RequestParam(required = false) Integer size,
                                                                       @RequestParam(required = false) Long eligibleEmployeeType,
                                                                       @RequestParam(required = false) Long nomineeEmployeeType,
                                                                       @RequestParam(required = false) Long awardId) {
        Page<AwardEmployeeTypesDTO> awardEmployeeTypes = awardEmployeeTypesService.getAllAwardEmployeeTypes(pageNumber, size, eligibleEmployeeType, nomineeEmployeeType, awardId);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                awardEmployeeTypes.getContent(), awardEmployeeTypes.getPageable().getPageNumber(), awardEmployeeTypes.getPageable().getPageSize(),
                awardEmployeeTypes.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RewardsResponseDTO> getAwardEmployeeTypes(@NotNull @PathVariable Long id) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                awardEmployeeTypesService.getAwardEmployeeTypesById(id), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<AwardEmployeeTypesDTO> createAwardEmployeeTypes(@NotNull @Valid @RequestBody AwardEmployeeTypesDTO awardEmployeeType) {
        return new ResponseEntity<>(awardEmployeeTypesService.createAwardEmployeeTypes(awardEmployeeType)
                , HttpStatus.CREATED);
    }


    @Validated(OnUpdate.class)
    @PutMapping("/{id}")
    public ResponseEntity<RewardsResponseDTO> updateAwardEmployeeTypes(
            @NotNull @PathVariable Long id, @NotNull @Valid @RequestBody AwardEmployeeTypesDTO awardEmployeeTypesDTO) {
        AwardEmployeeTypesDTO updateAwardEmployeeType = awardEmployeeTypesService.updateAwardEmployeeTypesById(id, awardEmployeeTypesDTO);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(updateAwardEmployeeType, null, null, null,
                null, RewardAppConstant.SUCCESS), HttpStatus.OK);

    }

    @DeleteMapping("/{id}")
    public void deleteAwardEmployeeTypes(@NotNull @PathVariable Long id) {
        awardEmployeeTypesService.deleteAwardEmployeeTypesById(id);

    }

}
