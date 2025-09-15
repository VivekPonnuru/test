package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.Nominee;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NomineeRepository extends CrudRepository<Nominee, Long>, JpaSpecificationExecutor<Nominee> {

    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH, attributePaths = {"nomineeEmployee", "nominatedByEmployee", "award", "quarter", "award.frequency"})
    Nominee findFirstByAward_IdAndQuarter_IdAndNominatedByEmployee_IdOrderByCreatedDateDesc(Long awardId, Long quarterId, Long nominatedBy);

    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH, attributePaths = {"nomineeEmployee", "nominatedByEmployee", "award", "quarter", "award.frequency"})
    List<Nominee> findAllByAward_IdAndQuarter_IdAndNomineeEmployee_IdAndIsActive(Long awardId, Long quarterId, Long nomineeId, boolean status);
}

