package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Frequency;
import com.bilvantis.rewards.data.model.FrequencyDTO;

public class FrequencySupport {

    public static FrequencyDTO convertFrequencyEntityToFrequencyDTO(Frequency frequency){
        FrequencyDTO frequencyDTO = new FrequencyDTO();
        frequencyDTO.setId(frequency.getId());
        frequencyDTO.setName(frequency.getName());
        frequencyDTO.setIsActive(frequency.getIsActive());
        frequencyDTO.setCreatedBy(frequency.getCreatedBy());
        frequencyDTO.setCreatedDate(frequency.getCreatedDate());
        frequencyDTO.setUpdatedBy(frequency.getUpdatedBy());
        frequencyDTO.setUpdatedDate(frequency.getUpdatedDate());
        return frequencyDTO;
    }

    public static Frequency convertFrequencyDTOToFrequencyEntity(FrequencyDTO frequencyDTO){
        Frequency frequency = new Frequency();
        frequency.setId(frequencyDTO.getId());
        frequency.setName(frequencyDTO.getName());
        frequency.setIsActive(frequencyDTO.getIsActive());
        frequency.setCreatedBy(frequencyDTO.getCreatedBy());
        frequency.setCreatedDate(frequencyDTO.getCreatedDate());
        frequency.setUpdatedBy(frequencyDTO.getUpdatedBy());
        frequency.setUpdatedDate(frequencyDTO.getUpdatedDate());
        return frequency;
    }
}
