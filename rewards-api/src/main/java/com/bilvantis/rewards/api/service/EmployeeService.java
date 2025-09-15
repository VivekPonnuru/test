package com.bilvantis.rewards.api.service;


import com.bilvantis.rewards.data.model.EmployeeAwardsResponseDTO;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;


public interface EmployeeService <I extends EmployeeDTO, ID extends Serializable>{

    List<I> getManagersDirectAndIndirectReportees(ID managerId);

    I createEmployee(I employeeDTO);

    Page<I> getAllEmployees(Integer pageNumber, Integer size, String searchTerm);

    I getEmployeeById(ID id);

    I updateEmployeeById(ID id, I rewardsRequestDTO);

    void deleteEmployeeById(ID id);

    List<EmployeeAwardsResponseDTO> getEmployeeAwardsById(ID id, Long quarterId, Long month);
    List<I> getAllPotentialNomineesByAwardId(ID awardId,ID employeeTypeId,ID employeeId);
    String validateEmployeesExcelData(MultipartFile multipartFile);

}
