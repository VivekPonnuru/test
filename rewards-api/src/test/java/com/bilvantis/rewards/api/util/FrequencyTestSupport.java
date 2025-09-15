package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Frequency;
import com.bilvantis.rewards.data.model.FrequencyDTO;

import java.util.Date;

public class FrequencyTestSupport {

    public static Frequency createFrequency(Long frequencyId){
        Frequency frequency = new Frequency();
        frequency.setId(frequencyId);
        frequency.setName("Quarterly");
        frequency.setIsActive(true);
        frequency.setCreatedBy("SYSTEM");
        frequency.setCreatedDate(new Date());
        frequency.setUpdatedBy("SYSTEM");
        frequency.setUpdatedDate(new Date());
        return frequency;
    }
    public static FrequencyDTO createFrequencyDTO(Long frequencyId){
        FrequencyDTO frequencyDTO = new FrequencyDTO();
        frequencyDTO.setId(frequencyId);
        frequencyDTO.setName("Quarterly");
        frequencyDTO.setIsActive(true);
        frequencyDTO.setCreatedBy("SYSTEM");
        frequencyDTO.setCreatedDate(new Date());
        frequencyDTO.setUpdatedBy("SYSTEM");
        frequencyDTO.setUpdatedDate(new Date());
        return frequencyDTO;
    }
}
