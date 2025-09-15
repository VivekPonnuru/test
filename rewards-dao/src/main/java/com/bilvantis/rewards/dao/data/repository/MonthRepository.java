package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.Month;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonthRepository extends JpaRepository<Month, Long> {

    Month findByIsActive(boolean isActive);
    Month findByName(String name);
}
