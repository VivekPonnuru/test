package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.model.LoginResponseDTO;

import java.io.Serializable;

public interface LoginService<I extends EmployeeDTO, ID extends Serializable> {
    LoginResponseDTO verifyEmployeeLogin(String empId, String employeePassword);

    I changeEmployeeLoginPassword(String empId, String oldEmployeePassword, String newEmployeePassword);

    String sendOneTimePasswordMail(String empId);

    I changeEmployeeOtpDetails(String empId, String oneTimePassword, String newEmployeePassword);
    LoginResponseDTO verifyEmployeeLoginWithEmail(String emailId);

}
