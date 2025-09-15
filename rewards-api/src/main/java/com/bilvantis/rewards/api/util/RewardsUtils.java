package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Nominee;
import com.bilvantis.rewards.data.model.MonthDTO;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

import static com.bilvantis.rewards.api.service.RewardApiConstant.MONTHLY;

public class RewardsUtils {

    public static boolean checkForMonthlyAward(Nominee nominee, MonthDTO month) {

        if(StringUtils.equals(nominee.getAward().getFrequency().getName(), MONTHLY)) {
            if(Objects.nonNull(month) && nominee.getMonth().getId() == month.getId()) {
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }
}
