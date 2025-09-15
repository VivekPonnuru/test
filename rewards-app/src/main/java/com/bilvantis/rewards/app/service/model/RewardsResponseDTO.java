package com.bilvantis.rewards.app.service.model;

import com.bilvantis.rewards.api.exception.ErrorResponse;
import com.bilvantis.rewards.data.model.PageDetailsDTO;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class RewardsResponseDTO extends PageDetailsDTO {

    private Object body;
    private String status;
    private List<ErrorResponse> errors;

}
