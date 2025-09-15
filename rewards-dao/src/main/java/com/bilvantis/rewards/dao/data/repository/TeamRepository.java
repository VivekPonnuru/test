package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TeamRepository extends JpaRepository<Team,Long> {
}
