package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.RatingsService;
import com.bilvantis.rewards.api.util.RatingsSupport;
import com.bilvantis.rewards.api.util.RewardsApiConstant;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Ratings;
import com.bilvantis.rewards.dao.data.repository.RatingsRepository;
import com.bilvantis.rewards.data.model.RatingsDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service("ratingsServiceImpl")
@Slf4j
public class RatingsServiceImpl implements RatingsService<RatingsDTO> {

    @Autowired
    private RatingsRepository ratingsRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    public List<RatingsDTO> getAllRatings() {
        try {
            List<Ratings> ratings = ratingsRepository.findAll();
            if (CollectionUtils.isNotEmpty(ratings)) {
                return ratings.stream()
                        .map(RatingsSupport::convertRatingsEntityToRatingsDTO)
                        .collect(Collectors.toList());

            } else {
                throw new ApplicationException(RewardsApiConstant.RATINGS_NOT_AVAILABLE);
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(RewardsApiConstant.RATINGS_NOT_AVAILABLE, e);
        }
    }
}
