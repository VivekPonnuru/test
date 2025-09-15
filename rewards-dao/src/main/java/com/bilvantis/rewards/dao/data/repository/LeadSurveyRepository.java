package com.bilvantis.rewards.dao.data.repository;

import com.bilvantis.rewards.dao.data.model.LeadSurvey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadSurveyRepository extends JpaRepository<LeadSurvey, Long>, JpaSpecificationExecutor<LeadSurvey> {

   boolean existsByHalfYearly_IdAndEmployeeId_IdAndManagerId_Id(Long halfYearly, Long employeeId, Long managerId);
   LeadSurvey findByEmployeeId_Id(Long employeeid);
   boolean existsByEmployeeId_Id(Long employeeid);
}
