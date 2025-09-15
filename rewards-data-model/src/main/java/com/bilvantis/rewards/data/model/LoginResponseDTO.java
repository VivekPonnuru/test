package com.bilvantis.rewards.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {

    private EmployeeDTO employeeDetails;

    private QuarterDTO quarterDetails;

    private MonthDTO monthDetails;

    private Boolean monthFlag;

}
