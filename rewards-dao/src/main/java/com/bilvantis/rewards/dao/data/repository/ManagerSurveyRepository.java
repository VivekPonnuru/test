package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.ManagerSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ManagerSurveyRepository extends JpaRepository<ManagerSurvey, Long>, JpaSpecificationExecutor<ManagerSurvey> {

    boolean existsByHalfYearly_IdAndEmployeeId_IdAndManagerId_Id(Long halfYearly, Long employeeId, Long managerId);

    ManagerSurvey findByEmployeeId_Id(Long employeeId);

    boolean existsByEmployeeId_Id(Long employeeId);

}
