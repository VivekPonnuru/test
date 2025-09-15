package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Ratings;
import com.bilvantis.rewards.data.model.RatingsDTO;

public class RatingsSupport {

    public static RatingsDTO convertRatingsEntityToRatingsDTO(Ratings ratings) {

        RatingsDTO ratingsDTO = new RatingsDTO();
        ratingsDTO.setId(ratings.getId());
        ratingsDTO.setName(ratings.getName());
        ratingsDTO.setValue(ratings.getValue());
        ratingsDTO.setIsActive(ratings.getIsActive());
        ratingsDTO.setCreatedBy(ratings.getCreatedBy());
        ratingsDTO.setCreatedDate(ratings.getCreatedDate());
        ratingsDTO.setUpdatedBy(ratings.getUpdatedBy());
        ratingsDTO.setUpdatedDate(ratings.getUpdatedDate());

        return ratingsDTO;
    }
}
