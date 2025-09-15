package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.Award;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AwardRepository extends PagingAndSortingRepository<Award,Long>, CrudRepository<Award,Long> {
    Page<Award> findAll(Pageable pageable);

    Award findByNameAndFrequency_Id(String awardName,Long frequencyId);

    Award findByName(String awardName);
}
