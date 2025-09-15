package com.bilvantis.rewards.data.model;

import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NomineeDTO extends BaseDTO {

    @Null(groups = OnCreate.class, message = MESSAGE_ID_ON_CREATE)
    @NotNull(groups = OnUpdate.class, message = MESSAGE_ID_ON_UPDATE)
    private Long id;

    @NotNull(message = NOMINEE_EMPLOYEE_NOT_NULL)
    private EmployeeDTO nomineeEmployee;

    @NotNull(message = NOMINATED_EMPLOYEE_NOT_NULL)
    private EmployeeDTO nominatedByEmployee;

    @NotNull(message = AWARD_NOT_NULL)
    private AwardDTO award;

    @NotNull(message = QUARTER_NOT_NULL)
    private QuarterDTO quarter;

    private MonthDTO month;

    @NotNull(message = RATING_NOT_NULL)
    private Float averageRating;

    @NotNull(message = COMMENTS_NOT_NULL)
    private String comments;
}
