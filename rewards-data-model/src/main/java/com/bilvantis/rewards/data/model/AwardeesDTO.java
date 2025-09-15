package com.bilvantis.rewards.data.model;

import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.MESSAGE_ID_ON_CREATE;
import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.MESSAGE_ID_ON_UPDATE;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class AwardeesDTO extends BaseDTO {

    @Null(groups = OnCreate.class, message = MESSAGE_ID_ON_CREATE)
    @NotNull(groups = OnUpdate.class, message = MESSAGE_ID_ON_UPDATE)
    private Long id;

    private EmployeeDTO employee;

    private AwardDTO award;

    private QuarterDTO quarter;

    private String teamName;

    private MonthDTO month;
}
