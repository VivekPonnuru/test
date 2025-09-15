package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.AwardDTO;
import org.springframework.data.domain.Page;

import java.io.Serializable;

public interface AwardService<I extends AwardDTO, ID extends Serializable> {
    I createAward(I awardDTO);

    Page<I> getAllAwards(Integer pageNumber, Integer pageSize);

    I getAwardById(ID id);

    I updateAwardById(ID id, I awardDTO);

    void deleteAwardById(ID id);
}
