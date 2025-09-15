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
public class QuarterDTO extends BaseDTO {

    @Null(groups = OnCreate.class, message = MESSAGE_ID_ON_CREATE)
    @NotNull(groups = OnUpdate.class, message = MESSAGE_ID_ON_UPDATE)
    private Long id;

    @NotBlank(message = MESSAGE_QUARTER_NAME)
    private String name;

    @NotBlank(message = MESSAGE_QUARTER_YEAR)
    private String year;

    private Date validTime;
}
