package com.bilvantis.rewards.data.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class NomineeResponseDTO {

    private EmployeeDTO nominee;

    private List<NomineeDTO> nominationDetails;

    private boolean activeStatus;
}
