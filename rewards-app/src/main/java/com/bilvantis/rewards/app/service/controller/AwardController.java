package com.bilvantis.rewards.app.service.controller;


import com.bilvantis.rewards.api.service.AwardService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.RewardsRequestResponseBuilder;
import com.bilvantis.rewards.data.model.AwardDTO;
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

@Validated
@RestController
@RequestMapping("/award")
public class AwardController {

    @Autowired
    @Qualifier("awardServiceImpl")
    private AwardService<AwardDTO, Long> awardService;

    @GetMapping
    public ResponseEntity<RewardsResponseDTO> getAllAwards(@RequestParam(required = false) Integer pageNumber,
                                                           @RequestParam(required = false) Integer size) {
        Page<AwardDTO> award = awardService.getAllAwards(pageNumber, size);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                award.getContent(), award.getPageable().getPageNumber(), award.getPageable().getPageSize(),
                award.getTotalPages(), null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RewardsResponseDTO> getAwardById(@NotNull @PathVariable Long id) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                awardService.getAwardById(id), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<AwardDTO> createAward(@NotNull @Valid @RequestBody AwardDTO awardDTO) {
        return new ResponseEntity<>(awardService.createAward(awardDTO), HttpStatus.CREATED);
    }

    @Validated(OnUpdate.class)
    @PutMapping("/{id}")
    public ResponseEntity<RewardsResponseDTO> updateAward(
            @NotNull @PathVariable Long id, @NotNull @Valid @RequestBody AwardDTO awardDTO) {
        AwardDTO updateAward = awardService.updateAwardById(id, awardDTO);
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(updateAward, null, null, null,
                null, RewardAppConstant.SUCCESS), HttpStatus.OK);

    }

    @DeleteMapping("/{id}")
    public void deleteAward(@NotNull @PathVariable Long id) {
        awardService.deleteAwardById(id);
    }
}
