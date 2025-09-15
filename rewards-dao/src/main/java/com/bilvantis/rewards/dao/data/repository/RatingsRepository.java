package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.Quarter;
import com.bilvantis.rewards.dao.data.model.Ratings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RatingsRepository extends JpaRepository<Ratings, Long> {

}
