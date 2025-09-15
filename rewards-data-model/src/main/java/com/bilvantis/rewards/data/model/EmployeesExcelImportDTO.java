package com.bilvantis.rewards.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class EmployeesExcelImportDTO {

    String employeeId;

    String firstName;

    String MiddleName;

    String lastName;

    String employeeType;

    String email;

    String dateOfBirth;

    String Gender;

    String mobileNumber;

    String jobTitle;

    String reportingTo;

    Date dateOfJoining;




}
