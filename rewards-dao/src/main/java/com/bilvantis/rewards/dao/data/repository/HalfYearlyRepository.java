package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.HalfYearly;
import com.bilvantis.rewards.dao.data.model.LeadSurvey;
import com.bilvantis.rewards.dao.data.model.Month;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HalfYearlyRepository extends JpaRepository<HalfYearly,Long> {

    HalfYearly findByIsActive(boolean isActive);

    HalfYearly findByName(String name);
}
