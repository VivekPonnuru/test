package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.EmployeeService;
import com.bilvantis.rewards.api.util.AwardSupport;
import com.bilvantis.rewards.api.util.EmployeeSupport;
import com.bilvantis.rewards.api.util.EmployeesExcelImport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.*;
import com.bilvantis.rewards.dao.data.repository.*;
import com.bilvantis.rewards.data.model.EmployeeAwardsResponseDTO;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.model.EmployeesExcelImportDTO;
import com.bilvantis.rewards.data.model.MonthDTO;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.service.RewardApiConstant.*;
import static com.bilvantis.rewards.api.util.AwardEmployeeTypesSupport.fetchNomineeEmployeeTypeIds;
import static com.bilvantis.rewards.api.util.EmployeeSupport.*;
import static com.bilvantis.rewards.api.util.RewardsApiConstant.*;
import static com.bilvantis.rewards.api.util.RewardsUtils.checkForMonthlyAward;

@Service("employeeServiceImpl")
@Slf4j
public class EmployeeServiceImpl implements EmployeeService<EmployeeDTO, Long> {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Autowired
    private AwardEmployeeTypesRepository awardEmployeeTypesRepository;

    @Autowired
    private NomineeRepository nomineeRepository;

    @Autowired
    private QuarterRepository quarterRepository;

    @Autowired
    private MonthRepository monthRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private EmployeeTypeRepository employeeTypeRepository;

    @Override
    public List<EmployeeDTO> getManagersDirectAndIndirectReportees(Long managerId) {
        List<EmployeeDTO> reportingEmployees = new ArrayList<>();
        getReportingEmployeesRecursive(managerId, reportingEmployees);
        return reportingEmployees;
    }

    private void getReportingEmployeesRecursive(Long managerId, List<EmployeeDTO> reportingEmployees) {
        List<Employee> directReports = employeeRepository.findByManagerId(managerId);
        for (Employee employee : directReports) {
            EmployeeDTO employeeDTO = convertEmployeeEntityToEmployeeDto(employee);
            reportingEmployees.add(employeeDTO);
            getReportingEmployeesRecursive(employee.getId(), reportingEmployees);
        }
    }

    /**
     * This method fetches all the employees with pagination
     *
     * @param pageNumber pageNumber
     * @param size       size
     * @return Page of EmployeeDTO
     */
    public Page<EmployeeDTO> getAllEmployees(Integer pageNumber, Integer size, String searchTerm) {
        try {
            // Fetch employees by page criteria
            Page<Employee> employeesPageable = findEmployeesByPageCriteria(searchTerm, pageNumber, size);
            if (CollectionUtils.isNotEmpty(employeesPageable.getContent())) {
                List<EmployeeDTO> employeeDTOList = employeesPageable.getContent().stream()
                        .map(EmployeeSupport::convertEmployeeEntityToEmployeeDto)
                        .collect(Collectors.toList());
                return new PageImpl<>(employeeDTOList, employeesPageable.getPageable(),
                        employeesPageable.getTotalElements());
            }
            throw new ResourceNotFoundException(rewardsProperties.getEmployeesNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e);
        }
    }

    /**
     * This method is to fetch Employee by EmployeeID
     *
     * @param id EmployeeID
     * @return EmployeeDTO
     */
    public EmployeeDTO getEmployeeById(Long id) {
        try {
            if (Objects.nonNull(id)) {
                // Fetch employee by Id
                Optional<Employee> optionalEmployee = employeeRepository.findById(id);
                if (optionalEmployee.isPresent()) {
                    return convertEmployeeEntityToEmployeeDto(optionalEmployee.get());
                }
                throw new ApplicationException(String.format(rewardsProperties.getEmployeeNotAvailableForId(), id));
            }
            throw new ApplicationException(rewardsProperties.getEmployeeIdMandatory());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable(), e);
        }
    }

    /**
     * This method is to create an employee in the system to be eligible for awarding/awarded
     *
     * @param employeeDTO EmployeeDTO
     * @return EmployeeDTO
     */
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        try {

            // Set FirstTimeUser
            employeeDTO.setFirstTimeUser(true);
            // Encoding the password while creating New Employee
            employeeDTO.setPassword(encodingPassword(employeeDTO.getPassword()));
            // Check if employee with employeeId already exists
            if (employeeRepository.existsByEmployeeId(employeeDTO.getEmployeeId())) {
                throw new ApplicationException(String.format(rewardsProperties.getEmployeeAlreadyExist(), employeeDTO.getEmployeeId()));
            }

            // Save employee
            Employee employee = employeeRepository.save(convertEmployeeDtoToEmployeeEntity(employeeDTO));

            // convert employee to employeeDto
            return convertEmployeeEntityToEmployeeDto(employee);

        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getEmployeeSaveFailed(), e);
        }
    }

    /**
     * This method updates an employee details from input employeeDTO matching the input ids
     *
     * @param id          Id
     * @param employeeDTO EmployeeDTO
     * @return Updated EmployeeDTO
     */
    public EmployeeDTO updateEmployeeById(Long id, EmployeeDTO employeeDTO) {
        try {

            // Validate given ID in URL and payload
            if (ObjectUtils.notEqual(id, employeeDTO.getId())) {
                throw new ApplicationException(String.format(rewardsProperties.getEmployeeIdMismatch(), id, employeeDTO.getId()));
            }

            // Fetch Employee by ID
            Optional<Employee> optionalEmployee = employeeRepository.findById(id);

            // Check if Employee is NULL
            if (optionalEmployee.isEmpty()) {
                throw new ResourceNotFoundException(String.format(rewardsProperties.getEmployeeNotAvailableForId(), id));
            }

            // Save updated Employee details
            Employee updateEmployee = employeeRepository.save(convertEmployeeDtoToEmployeeEntity(employeeDTO));

            // Convert EmployeeEntity to EmployeeDto
            return convertEmployeeEntityToEmployeeDto(updateEmployee);

        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e);
        }
    }

    /**
     * This method soft delete an employee details from input employeeDTO matching the input ids
     *
     * @param id Id
     */
    public void deleteEmployeeById(Long id) {
        try {
            Optional<Employee> employeeOpt = employeeRepository.findById(id);
            if (employeeOpt.isPresent()) {
                Employee employee = employeeOpt.get();
                employee.setIsActive(false);
                employeeRepository.save(employee);
            } else {
                throw new ResourceNotFoundException(String.format(rewardsProperties.getEmployeeNotAvailableForId(), id));
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable(), e);
        }
    }

    public List<EmployeeAwardsResponseDTO> getEmployeeAwardsById(Long id, Long quarterId, Long monthId) {
        try {
            //Fetch quarter by Id
            Optional<Quarter> optionalQuarter = quarterRepository.findById(quarterId);
            if (optionalQuarter.isPresent()) {
                // Fetch employee awards by Id
                Optional<Employee> optionalEmployee = employeeRepository.findById(id);
                if (optionalEmployee.isPresent()) {
                    Set<Award> employeeAwards = awardEmployeeTypesRepository
                            .findAllByEligibleEmployeeType_Id(optionalEmployee.get().getEmployeeType()
                                    .getId()).stream().map(AwardEmployeeTypes::getAward).collect(Collectors.toSet());
                    List<EmployeeAwardsResponseDTO> employeeAwardsResponseDTOS = new ArrayList<>();
                    if(Objects.nonNull(monthId)) {
                        Optional<Month> optionalMonth = monthRepository.findById(monthId);
                        if (optionalMonth.isPresent()) {
                            employeeAwards = employeeAwards.stream().filter(award -> award.getFrequency().getName()
                                    .equalsIgnoreCase(MONTHLY)).collect(Collectors.toSet());
                            employeeAwards.forEach(award -> employeeAwardsResponseDTOS.add(
                                    getEmployeeAwardsResponse(award, quarterId, id, monthId)));
                        } else {
                            throw new ApplicationException(String.format(rewardsProperties.getMonthsNotAvailable(), monthId));
                        }
                    } else {
                        employeeAwards = employeeAwards.stream().filter(award -> award.getFrequency().getName()
                                .equalsIgnoreCase(QUARTERLY)).collect(Collectors.toSet());
                        employeeAwards.forEach(award -> employeeAwardsResponseDTOS.add(
                                getEmployeeAwardsResponse(award, quarterId, id, null)));
                    }

                    return employeeAwardsResponseDTOS;
                }
                throw new ApplicationException(String.format(rewardsProperties.getEmployeeNotAvailableForId(), id));
            }
            throw new ApplicationException(String.format(rewardsProperties.getQuarterNotAvailableForId(), quarterId));
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable(), e);
        }
    }

    /**
     * Find employee by searchTerm, page, size
     *
     * @param searchTerm SearchTerm
     * @param page       Page
     * @param size       Size
     * @return Page of Employee
     */
    private Page<Employee> findEmployeesByPageCriteria(String searchTerm, Integer page, Integer size) {
        Sort sort = Sort.by(Sort.Direction.ASC, EMPLOYEE_ID_CONSTANT);
        Page<Employee> pageEmployee = employeeRepository.findAll(new Specification<Employee>() {
            @Override
            public Predicate toPredicate(Root<Employee> root, CriteriaQuery<?> query, CriteriaBuilder criteriaBuilder) {
                List<Predicate> predicates = new ArrayList<>();
                predicates.add(criteriaBuilder.and(criteriaBuilder.equal(root.get("isActive"), true)));

                // Search on firstName, lastName, employeeId
                if (StringUtils.isNotBlank(searchTerm)) {
                    predicates.add(criteriaBuilder.or(
                            criteriaBuilder.like(criteriaBuilder.upper(root.get("firstName")), "%" +
                                    searchTerm.toUpperCase() + "%"),
                            criteriaBuilder.like(criteriaBuilder.upper(root.get("lastName")), "%" +
                                    searchTerm.toUpperCase() + "%"),
                            criteriaBuilder.like(criteriaBuilder.upper(root.get("employeeId")), "%" +
                                    searchTerm.toUpperCase() + "%"))
                    );
                }
                // IsActive TRUE
                predicates.add(criteriaBuilder.and(criteriaBuilder.isTrue(root.get("isActive"))));

                return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
            }
        }, rewardsProperties.getPageRequest(page, size, sort));
        pageEmployee.getTotalElements();        // get total elements
        pageEmployee.getTotalPages();           // get total pages
        pageEmployee.getContent();       // get List of Employee
        return pageEmployee;
    }

    /**
     * This method is to fetch Eligible Employees List by Award Id
     * @param awardId
     * @return List of EmployeeDTO
     */

    @Override
    public List<EmployeeDTO> getAllPotentialNomineesByAwardId(Long awardId,Long employeeTypeId,Long employeeId) {

        try {
            if (Objects.nonNull(awardId)) {
                //Fetching the Award Employee Types by passing the Award id.
                if (awardId.equals(AWARD_ID_1) || awardId.equals(AWARD_ID_2)) {
                    List<AwardEmployeeTypes> awardEmployeeTypes = awardEmployeeTypesRepository
                            .findAllByAward_IdAndEligibleEmployeeType_Id(awardId, employeeTypeId);
                    if (CollectionUtils.isNotEmpty(awardEmployeeTypes)) {
                        //Collecting the list of id's of Eligible Employee Type ids from the awardEmployeeTypesList
                        List<Long> awardPotentialNomineeEmployeeTypesIds = fetchNomineeEmployeeTypeIds(awardEmployeeTypes);
                        //Fetching the Eligible Employee List by passing the List of Eligible Employee Type Ids.
                        List<Employee> eligiblePotentialNominees = employeeRepository.
                                findByEmployeeType_IdIn(awardPotentialNomineeEmployeeTypesIds);
                        if (CollectionUtils.isNotEmpty(eligiblePotentialNominees)) {
                            eligiblePotentialNominees.removeIf(employee -> employee.getId().equals(employeeId));
                            return eligiblePotentialNominees.stream()
                                    .map(EmployeeSupport::convertEmployeeEntityToEmployeeDto)
                                    .collect(Collectors.toList());
                        }
                        throw new ApplicationException(String.format(rewardsProperties.
                                getPotentialNomineeNotAvailableForGivenAwardId(), awardId));

                    }
                    throw new ApplicationException(String.format(rewardsProperties.getAwardEmployeeTypeNotExistForAwardId(), awardId));
                }else {
                  return this.getManagersDirectAndIndirectReportees(employeeId);
                }
            }
            throw new ApplicationException(rewardsProperties.getAwardIdMandatory());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable(), e);
        }
    }


    private EmployeeAwardsResponseDTO getEmployeeAwardsResponse(Award award, Long quarterId, Long employeeId, Long monthId) {
        EmployeeAwardsResponseDTO employeeAwardsResponseDTO = new EmployeeAwardsResponseDTO();
        employeeAwardsResponseDTO.setAward(AwardSupport.convertAwardEntityToAwardDTO(award));
        //Check if the user already nominated for the award
        Nominee nominee = nomineeRepository.findFirstByAward_IdAndQuarter_IdAndNominatedByEmployee_IdOrderByCreatedDateDesc(
                award.getId(), quarterId, employeeId);
        MonthDTO monthDTO = new MonthDTO();
        monthDTO.setId(monthId);
        if (Objects.nonNull(nominee) && checkForMonthlyAward(nominee, monthDTO)) {
            employeeAwardsResponseDTO.setVoteStatus(true);
            employeeAwardsResponseDTO.setNomineeId(nominee.getNomineeEmployee().getEmployeeId());
            employeeAwardsResponseDTO.setNomineeName(nominee.getNomineeEmployee().getFirstName()+" "+nominee
                    .getNomineeEmployee().getLastName());
            employeeAwardsResponseDTO.setAverageRating(nominee.getAverageRating());
            employeeAwardsResponseDTO.setComments(nominee.getComments());
            employeeAwardsResponseDTO.setQuarterName(nominee.getQuarter().getName());
        }

        return employeeAwardsResponseDTO;
    }

    /**
     * This method saves employees from excel data if they were already there then update will be done
     *
     * @param employeesExcelImportDTOList
     * @return String as success/failed message
     */
    public String saveEmployeesData( List<EmployeesExcelImportDTO> employeesExcelImportDTOList) {

        // fetch all Teams
        List<Team> teamList = teamRepository.findAll();

        //fetch all EmployeeTypes
        List<EmployeeType> employeeTypeList = employeeTypeRepository.findAll();

        //fetch all Employees
        List<Employee> employeeList  =  employeeRepository.findAll();

        // Converting employeesList to map of employeeId and Employee
        Map<Long, Employee> employeesMap = employeeList.stream().collect(Collectors.toMap(Employee::getId , employee -> employee));

        // Mapping employeesExcelImportDTO List to Employee List
        List<Employee> employeesList = employeesExcelImportDTOList.stream().map(employeesExcelImportDTO -> convertEmployeeExcelDTOToEmployee(employeesExcelImportDTO,teamList, employeeTypeList, employeesMap, employeeList )).collect(Collectors.toList());

        try {
            List<Employee> saveLaterEmployees = employeesList.stream().filter(employee -> StringUtils.isEmpty(employee.getEmployeeId())).toList();
            List<Employee> saveEmployees = employeesList.stream().filter(employee -> StringUtils.isNotBlank(employee.getEmployeeId())).toList();

            // Save/update employees who are having managerids
            employeeRepository.saveAll(saveEmployees);
            
            // fetch updated employees list
            List<Employee> employeeListLatest  =  employeeRepository.findAll();

            //Converting  to a set of employeeIds with failed employees list
            Set<String> employeeIds = saveLaterEmployees.stream()
                    .map(Employee::getEmployeeId)
                    .collect(Collectors.toSet());

            // filtering the list of EmployeesExcelImportDTO with set of employeeIds
            List<EmployeesExcelImportDTO> matchingDTOs = employeesExcelImportDTOList.stream()
                    .filter(dto -> employeeIds.contains(dto.getEmployeeId()))
                    .collect(Collectors.toList());

            // Mapping employeesExcelImportDTO List to Employee List
            Map<Long, Employee> employeesMapFailed = employeeListLatest.stream().collect(Collectors.toMap(Employee::getId , employee -> employee));
            List<Employee> failedEmployees = matchingDTOs.stream().map(employeesExcelImportDTO -> convertEmployeeExcelDTOToEmployee(employeesExcelImportDTO,teamList, employeeTypeList, employeesMapFailed, employeeListLatest )).collect(Collectors.toList());

            employeeRepository.saveAll(failedEmployees);
        }
        catch (Exception e){
            e.printStackTrace();
            throw new ApplicationException(EMPLOYEES_EXCEL_IMPORT_FAILED, e);
        }

        return null;
    }


    public String  validateEmployeesExcelData(MultipartFile multipartFile){
        if(EmployeesExcelImport.isValidExcelFile(multipartFile)){
            try {
                List<EmployeesExcelImportDTO> employeesDataFromExcel = EmployeesExcelImport.getEmployeesDataFromExcel(multipartFile.getInputStream());
                saveEmployeesData(employeesDataFromExcel);
                return EXCEL_DATA_IMPORTED_SUCCESSFULLY;
            } catch (IOException e) {
                throw new IllegalArgumentException(INVALID_FILE);
            }
        }
        else{
            return INVALID_FILE;
        }

    }

    /**
     *This method will convert EmployeesExcelImportDTO to list of Employee
     *
     * @param employeesExcelImportDTO
     * @param teams
     * @param employeeTypes
     * @param employeesMap
     * @return Employee
     */
    public static Employee convertEmployeeExcelDTOToEmployee(EmployeesExcelImportDTO employeesExcelImportDTO,List<Team> teams, List<EmployeeType> employeeTypes, Map<Long, Employee> employeesMap, List<Employee> employeesList){
        Employee employee  = new Employee();
        employee.setEmployeeId(employeesExcelImportDTO.getEmployeeId());
        employee.setEmail(employeesExcelImportDTO.getEmail());
        if(StringUtils.isNotBlank(employeesExcelImportDTO.getMiddleName())) {
            employee.setFirstName(employeesExcelImportDTO.getFirstName() +""+ employeesExcelImportDTO.getMiddleName());
        }
        else{
            employee.setFirstName(employeesExcelImportDTO.getFirstName());
        }
        employee.setJoiningDate(employeesExcelImportDTO.getDateOfJoining());
        employee.setLastName(employeesExcelImportDTO.getLastName());
        employee.setPhoneNumber(employeesExcelImportDTO.getMobileNumber());
        //filter managerId with name
        Optional<Long> managerId = employeesMap.entrySet().stream()
                .filter(entry -> StringUtils.equalsIgnoreCase(
                       StringUtils.isNotBlank (entry.getValue().getFirstName() + entry.getValue().getLastName())?(entry.getValue().getFirstName() + entry.getValue().getLastName()).replaceAll("\\s+", ""):null,
                        StringUtils.isNotBlank (employeesExcelImportDTO.getReportingTo())? employeesExcelImportDTO.getReportingTo().replaceAll("\\s+", ""):null
                ))
                .map(Map.Entry::getKey)
                .findFirst();
        //filter Team with team name
        Team teamName = teams.stream()
                .filter(team -> StringUtils.equalsIgnoreCase(
                      team.getName(),
                        handleTeamName( employeesExcelImportDTO.getEmployeeType())
                ))
                .findFirst().orElse(null);
        EmployeeType designation = employeeTypes.stream()
                .filter(employeeType -> StringUtils.equalsIgnoreCase(
                        employeeType.getDesignation(),
                        employeesExcelImportDTO.getJobTitle()
                ))
                .findFirst().orElse(null);

        employee.setIsAdmin(Boolean.FALSE);
        employee.setManagerId(managerId.orElse(null));
        employee.setTeam(teamName);
        employee.setEmployeeType(designation);
        employee.setIsActive(true);
        Employee filteredEmployee = employeesList.stream().filter(existingEmployee -> StringUtils.equals(existingEmployee.getEmployeeId(), employeesExcelImportDTO.getEmployeeId())).findFirst().orElse(null);
         if(!Objects.nonNull(filteredEmployee)) {
             employee.setFirstTimeUser(true);
             employee.setCreatedBy(ADMIN);
             employee.setPassword(DEFAULT_PASSWORD);
             employee.setFirstTimeUser(true);
         }
         else{
             employee.setId(filteredEmployee.getId());
             employee.setCreatedBy(filteredEmployee.getCreatedBy());
             employee.setCreatedDate(filteredEmployee.getCreatedDate());
             employee.setFirstTimeUser(filteredEmployee.getFirstTimeUser());
             if(StringUtils.isNotBlank(filteredEmployee.getPassword())){
                 employee.setPassword(filteredEmployee.getPassword());
             }
             else{
                 employee.setPassword(DEFAULT_PASSWORD);
             }
         }
        employee.setUpdatedBy(ADMIN);
        return employee;
    }

    /**
     *
     * @param value
     * @return matching full Team Name
     */
    private  static String handleTeamName(String value){
        if(StringUtils.equals(value,DE)){
            return DIGITAL_ENGINEERING;
        }
        else if(StringUtils.equals(value,CDE)){
            return CLOUD_DATA_ENGINEERING;
        }
        else{
            return value;
        }

    }

}
