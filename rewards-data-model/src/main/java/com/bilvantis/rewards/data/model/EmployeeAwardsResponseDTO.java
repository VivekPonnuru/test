package com.bilvantis.rewards.data.model;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeeAwardsResponseDTO {

    private AwardDTO award;

    private boolean voteStatus = false;

    private String nomineeId;

    private String nomineeName;

    private Float averageRating;

    private String comments;

    private String quarterName;
}
