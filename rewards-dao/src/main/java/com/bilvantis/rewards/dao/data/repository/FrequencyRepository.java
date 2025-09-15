package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.Frequency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FrequencyRepository extends JpaRepository<Frequency, Long> {

    Frequency findByName(String name);

}
