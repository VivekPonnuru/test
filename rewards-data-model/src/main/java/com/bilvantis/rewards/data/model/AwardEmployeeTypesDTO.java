package com.bilvantis.rewards.data.model;

import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.MESSAGE_ID_ON_CREATE;
import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.MESSAGE_ID_ON_UPDATE;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AwardEmployeeTypesDTO extends BaseDTO implements Serializable {

    @Null(groups = OnCreate.class, message = MESSAGE_ID_ON_CREATE)
    @NotNull(groups = OnUpdate.class, message = MESSAGE_ID_ON_UPDATE)
    private Long id;
    private EmployeeTypeDTO eligibleEmployeeType;
    private EmployeeTypeDTO nomineeEmployeeType;
    private AwardDTO award;
}
