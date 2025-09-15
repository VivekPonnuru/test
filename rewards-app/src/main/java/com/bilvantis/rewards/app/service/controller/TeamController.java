package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.TeamService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.TeamDTO;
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

@RestController
@RequestMapping("/team")
@Validated
public class TeamController {

    @Autowired
    @Qualifier("teamServiceImpl")
    private TeamService<TeamDTO, Long> teamService;

    @GetMapping
    public ResponseEntity<UserResponseDTO> getAllTeams() {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                teamService.getAllTeams(), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getTeamById(@PathVariable @NotNull Long id) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                teamService.getTeamById(id), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @Validated(OnCreate.class)
    @PostMapping
    public ResponseEntity<TeamDTO> createTeam
            (@NotNull @Valid @RequestBody TeamDTO teamDTO) {
        return new ResponseEntity<>(teamService.createTeam(teamDTO), HttpStatus.CREATED);
    }

    @Validated(OnUpdate.class)
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateTeam
            (@NotNull @PathVariable Long id, @NotNull @Valid @RequestBody TeamDTO teamDTO) {
        return new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                teamService.updateTeam(id, teamDTO), RewardAppConstant.SUCCESS, null),
                HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public void deleteTeamById(@NotNull @PathVariable Long id) {
        teamService.deleteTeam(id);
    }
}
