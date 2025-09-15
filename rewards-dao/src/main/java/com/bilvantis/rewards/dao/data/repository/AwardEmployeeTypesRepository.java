package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AwardEmployeeTypesRepository extends PagingAndSortingRepository<AwardEmployeeTypes, Long>, CrudRepository<AwardEmployeeTypes, Long>,
        JpaSpecificationExecutor<AwardEmployeeTypes> {

//    Page<AwardEmployeeTypes> findAll(Pageable pageable);

    List<AwardEmployeeTypes> findAllByAward_Id(Long awardId);
    List<AwardEmployeeTypes> findAllByAward_IdAndEligibleEmployeeType_Id(Long awardId,Long eligibleEmployeeTypeId);

    AwardEmployeeTypes findByAward_IdAndEligibleEmployeeType_IdAndNomineeEmployeeType_Id(Long awardId, Long eligibleEmployeeTypeId,Long nomineeEmployeeTypeId);

    Page<AwardEmployeeTypes> findAll(Pageable pageRequest);

    @EntityGraph(type = EntityGraph.EntityGraphType.FETCH, attributePaths = {"eligibleEmployeeType", "nomineeEmployeeType", "award.frequency"})
    List<AwardEmployeeTypes> findAllByEligibleEmployeeType_Id(Long eligibleEmployeeTypeId);

}
