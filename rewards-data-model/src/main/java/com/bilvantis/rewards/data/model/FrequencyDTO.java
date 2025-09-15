package com.bilvantis.rewards.data.model;

import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.*;

import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class FrequencyDTO extends BaseDTO {

    @Null(groups = OnCreate.class, message = MESSAGE_ID_ON_CREATE)
    @NotNull(groups = OnUpdate.class, message = MESSAGE_ID_ON_UPDATE)
    private Long id;

    @NotBlank(message = MESSAGE_FREQUENCY_NAME)
    private String name;

}
