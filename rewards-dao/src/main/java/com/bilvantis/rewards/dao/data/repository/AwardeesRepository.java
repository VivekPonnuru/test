package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AwardeesRepository extends PagingAndSortingRepository<Awardees,Long>, CrudRepository<Awardees,Long>,
        JpaSpecificationExecutor<Awardees> {
    Page<Awardees> findAll(Pageable pageable);

    Awardees findByEmployeeAndAwardAndQuarter(Employee employee, Award award, Quarter quarter);

    Awardees findByEmployeeAndAwardAndQuarterAndMonth(Employee employee, Award award, Quarter quarter, Month month);
}
