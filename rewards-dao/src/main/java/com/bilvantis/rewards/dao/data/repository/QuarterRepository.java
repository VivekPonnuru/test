package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.Quarter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuarterRepository extends JpaRepository<Quarter, Long> {

    Quarter findByIsActive(boolean isActive);

    List<Quarter> findByYearEquals(String year);
}
