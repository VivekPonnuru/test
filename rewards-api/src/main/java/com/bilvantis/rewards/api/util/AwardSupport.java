package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.data.model.AwardDTO;

import static com.bilvantis.rewards.api.util.FrequencySupport.*;

public class AwardSupport {
    public static AwardDTO convertAwardEntityToAwardDTO(Award award)
    {
        AwardDTO awardDTO =new AwardDTO();
        awardDTO.setId(award.getId());
        awardDTO.setName(award.getName());
        awardDTO.setDescription(award.getDescription());
        awardDTO.setCriteria(award.getCriteria());
        awardDTO.setFrequency(convertFrequencyEntityToFrequencyDTO(award.getFrequency()));
        awardDTO.setIsActive(award.getIsActive());
        awardDTO.setCreatedDate(award.getCreatedDate());
        awardDTO.setCreatedBy(award.getCreatedBy());
        awardDTO.setUpdatedBy(award.getUpdatedBy());
        awardDTO.setUpdatedDate(award.getUpdatedDate());
        return awardDTO;

    }

    public static Award convertAwardDTOToAwardEntity(AwardDTO awardDTO)
    {
        Award award =new Award();
        award.setId(awardDTO.getId());
        award.setName(awardDTO.getName());
        award.setDescription(awardDTO.getDescription());
        award.setCriteria(awardDTO.getCriteria());
        award.setFrequency(convertFrequencyDTOToFrequencyEntity(awardDTO.getFrequency()));
        award.setIsActive(awardDTO.getIsActive());
        award.setCreatedDate(awardDTO.getCreatedDate());
        award.setCreatedBy(awardDTO.getCreatedBy());
        award.setUpdatedDate(awardDTO.getUpdatedDate());
        award.setUpdatedBy(awardDTO.getUpdatedBy());
        return award;
    }
    public static void updateAwardFromDto(Award award, AwardDTO awardDTO) {
        award.setId(awardDTO.getId());
        award.setName(awardDTO.getName());
        award.setDescription(awardDTO.getDescription());
        award.setCriteria(awardDTO.getCriteria());
        award.setFrequency(convertFrequencyDTOToFrequencyEntity(awardDTO.getFrequency()));
        award.setIsActive(awardDTO.getIsActive());
        award.setCreatedBy(awardDTO.getCreatedBy());
        award.setUpdatedDate(awardDTO.getUpdatedDate());
        award.setUpdatedBy(awardDTO.getUpdatedBy());

    }


}
