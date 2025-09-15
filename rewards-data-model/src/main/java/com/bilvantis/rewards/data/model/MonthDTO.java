package com.bilvantis.rewards.data.model;

import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.*;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class MonthDTO extends BaseDTO{

    @Null(groups = OnCreate.class, message = MESSAGE_ID_ON_CREATE)
    @NotNull(groups = OnUpdate.class, message = MESSAGE_ID_ON_UPDATE)
    private Long id;

    @NotNull(groups = OnCreate.class, message = MESSAGE_MONTH_NAME)
    private String name;

    private Date validTime;
}
