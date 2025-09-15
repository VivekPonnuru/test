package com.bilvantis.rewards.api.util;

import com.bilvantis.rewards.dao.data.model.Awardees;
import com.bilvantis.rewards.dao.data.model.Employee;
import com.bilvantis.rewards.dao.data.model.Nominee;
import com.bilvantis.rewards.data.model.AwardeesDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.bilvantis.rewards.api.util.AwardTestSupport.createAward;
import static com.bilvantis.rewards.api.util.AwardTestSupport.createAwardDTO;
import static com.bilvantis.rewards.api.util.EmployeeTestSupport.*;
import static com.bilvantis.rewards.api.util.EmployeeTypeTestSupport.createEmployeeType;
import static com.bilvantis.rewards.api.util.MonthTestSupport.createMonthDTO;
import static com.bilvantis.rewards.api.util.QuarterTestSupport.createQuarter;
import static com.bilvantis.rewards.api.util.QuarterTestSupport.createQuarterDTO;
import static com.bilvantis.rewards.api.util.TeamTestSupport.createTeam;

public class AwardeesServiceImplTestSupport {

    public static Awardees createAwardee(Long id) {
        Awardees awardees=new Awardees();
        awardees.setId(id);
        awardees.setEmployee(updateEmployeeData(id));
        awardees.setAward(createAward(id));
        awardees.setQuarter(createQuarter(id));
        return awardees;
    }
    public static AwardeesDTO creatingAwardeeDTO(Long id){
        AwardeesDTO awardeesDTO=new AwardeesDTO();
        awardeesDTO.setId(id);
        awardeesDTO.setAward(createAwardDTO(id));
        awardeesDTO.setEmployee(updateEmployeeDTOData(id));
        awardeesDTO.setQuarter(createQuarterDTO(id));
        return awardeesDTO;
    }
    public static Awardees createAwardeeGetById(Long id) {
        Awardees awardees=new Awardees();
        awardees.setId(id);
        awardees.setEmployee(createEmployee(id));
        awardees.setAward(createAward(id));
        awardees.setQuarter(createQuarter(id));
        return awardees;
    }


    public static AwardeesDTO updatingAwardeeDTO(Long id){
        AwardeesDTO awardeesDTO=new AwardeesDTO();
        awardeesDTO.setId(id);
        awardeesDTO.setAward(createAwardDTO(id));
        awardeesDTO.setEmployee(updateEmployeeDTOData(id));
        awardeesDTO.setQuarter(createQuarterDTO(id));
        return awardeesDTO;
    }
    public static AwardeesDTO updatingAwardeeDTOWithMonth(Long id){
        AwardeesDTO awardeesDTO=new AwardeesDTO();
        awardeesDTO.setId(id);
        awardeesDTO.setAward(createAwardDTO(id));
        awardeesDTO.setEmployee(updateEmployeeDTOData(id));
        awardeesDTO.setQuarter(createQuarterDTO(id));
        awardeesDTO.setMonth(createMonthDTO(id));
        return awardeesDTO;
    }
    public static AwardeesDTO updatingAwardeeUnMatchedDTO(Long id){
        AwardeesDTO awardeesDTO=new AwardeesDTO();
        awardeesDTO.setId(2L);
        awardeesDTO.setAward(createAwardDTO(id));
        awardeesDTO.setEmployee(updateEmployeeDTOData(id));
        awardeesDTO.setQuarter(createQuarterDTO(id));
        return awardeesDTO;
    }
    public static Awardees createAwardeeEmployee(Long id) {
        Awardees awardees=new Awardees();
        awardees.setId(id);
        awardees.setEmployee(createEmployeeAwardeeData(id));
        awardees.setAward(createAward(id));
        awardees.setQuarter(createQuarter(id));
        return awardees;
    }
    public static Employee createEmployeeAwardeeData(Long id) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setFirstName("Ram");
        employee.setLastName("Murthi");
        employee.setEmail("testz.hello@bivantis.io");
        employee.setPhoneNumber("097321223");
        employee.setTeam(createTeam(1L));
        employee.setEmployeeType(createEmployeeType(1L));
        employee.setJoiningDate(new Date());
        employee.setEmployeeId("178902");
        employee.setManagerId(2L);
        employee.setPassword("!ndkee@K");
        employee.setIsActive(false);
        employee.setFirstTimeUser(false);
        employee.setIsAdmin(false);
        employee.setOtp("7289");
        employee.setOtpGenerationTime(12986L);
        employee.setCreatedBy("Soujanya");
        employee.setCreatedDate(new Date());
        employee.setUpdatedBy("Soujanya");
        employee.setUpdatedDate(new Date());
        return employee;
    }
    public static List<AwardeesDTO> createListOfAwardees(Long id){
        List<AwardeesDTO> awardeesDTOList=new ArrayList<>();
        AwardeesDTO awardeesDTO = new AwardeesDTO();
        awardeesDTO.setId(2L);
        awardeesDTO.setAward(createAwardDTO(id));
        awardeesDTO.setEmployee(updateEmployeeDTOData(id));
        awardeesDTO.setQuarter(createQuarterDTO(id));

        awardeesDTOList.add(awardeesDTO);
        return awardeesDTOList;
    }
    public static Page<Awardees> createAwardeePageData(List<Long> awardeeId) {
        List<Awardees> awardeesList = new ArrayList<>();
        Awardees awardees=new Awardees();
        awardees.setId(1L);
        awardees.setEmployee(updateEmployeeData(1L));
        awardees.setAward(createAward(1L));
        awardees.setQuarter(createQuarter(1L));
        awardeesList.add(awardees);
        Page<Awardees> awardeesPage = new PageImpl<>(awardeesList);
        return awardeesPage;
    }
    public static Nominee findByAward_IdAndQuarter_IdAndNominatedByEmployee_Idnominee(Long awardId, Long quarterId, Long nominatedBy){
        Nominee nominee=new Nominee();
        nominee.setId(awardId);
        nominee.setNomineeEmployee(createNomineeEmployee());
        nominee.setNominatedByEmployee(createNominatedByEmployee(nominatedBy));
        nominee.setAward(createAward(1L));
        nominee.setQuarter(createQuarter(quarterId));
        nominee.setAverageRating(4F);
        nominee.setComments("good performer");
        return nominee;
    }


    public static List<Awardees> createAwardeeList(Long id) {
        List<Awardees> awardeesList=new ArrayList<>();
        Awardees awardees=new Awardees();
        awardees.setId(1L);
        awardees.setEmployee(updateEmployeeData(1L));
        awardees.setAward(createAward(1L));
        awardees.setQuarter(createQuarter(1L));
        awardeesList.add(awardees);
        return awardeesList;
    }
    public static List<Awardees> deleteAwardeeList(Long id) {
        List<Awardees> awardeesList=new ArrayList<>();
        Awardees awardees=new Awardees();
        awardees.setId(1L);
        awardees.setEmployee(updateEmployeeData(1L));
        awardees.setAward(createAward(1L));
        awardees.setQuarter(createQuarter(1L));
        awardeesList.add(awardees);
        return awardeesList;
    }
    public static Iterable<Awardees> createAwardeeIterableList(List<Awardees> awardeesList) {
        Iterable<Awardees> awardeesIterable=createAwardeeList(1L);
        Awardees awardees=new Awardees();
        awardees.setId(1L);
        awardees.setEmployee(updateEmployeeData(1L));
        awardees.setAward(createAward(1L));
        awardees.setQuarter(createQuarter(1L));
        awardeesList.add(awardees);
        return awardeesList;
    }
    public static List<Nominee> UpdateAwardeeToFalse(Long awardId, Long quarterId, Long nomineeId){
        List<Nominee> nomineeList=new ArrayList<>();
        Nominee nominee=new Nominee();
        nominee.setId(awardId);
        nominee.setNomineeEmployee(createNomineeEmployee());
        nominee.setAward(createAward(1L));
        nominee.setQuarter(createQuarter(quarterId));
        nominee.setAverageRating(4F);
        nominee.setComments("good performer");
        nomineeList.add(nominee);
        return nomineeList;
    }
}
