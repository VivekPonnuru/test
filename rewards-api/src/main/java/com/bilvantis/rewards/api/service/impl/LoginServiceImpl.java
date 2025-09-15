package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.*;
import com.bilvantis.rewards.api.util.EmailDetails;
import com.bilvantis.rewards.api.util.EmailSupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Employee;
import com.bilvantis.rewards.dao.data.repository.EmployeeRepository;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.model.LoginResponseDTO;
import com.bilvantis.rewards.data.model.MonthDTO;
import com.bilvantis.rewards.data.model.QuarterDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.bilvantis.rewards.api.service.RewardApiConstant.*;
import static com.bilvantis.rewards.api.util.EmployeeSupport.*;

@Service("loginServiceImpl")
@Slf4j
public class LoginServiceImpl implements LoginService<EmployeeDTO, Long> {

    @Autowired
    private RewardsProperties rewardsProperties;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    @Qualifier("employeeServiceImpl")
    private EmployeeService<EmployeeDTO, Long> employeeService;

    @Autowired
    @Qualifier("emailServiceImpl")
    private EmailService emailService;

    @Autowired
    @Qualifier("quarterServiceImpl")
    private QuarterService<QuarterDTO, Long> quarterService;

    @Autowired
    @Qualifier("monthServiceImpl")
    private MonthService<MonthDTO, Long> monthService;

    /**
     * Verifies employee login credentials.
     *
     * @param empId            employee ID used for login.
     * @param employeePassword The password provided for login.
     * @return LoginResponseDTO
     */
    @Override
    public LoginResponseDTO verifyEmployeeLogin(String empId, String employeePassword) {
        try {
            Optional<Employee> optionalEmployee = employeeRepository.findByEmployeeId(empId);
            if (optionalEmployee.isPresent()) {
                Employee employeeEntity = optionalEmployee.get();
                // Decoding the Password
                String decodedPassword = decodingPassword(employeeEntity.getPassword());
                // Comparing the dbDecodedPassword with the given login password
                if (StringUtils.equals(decodedPassword, employeePassword)) {
                    return processEmployeeLogin(employeeEntity);
                }
                throw new ApplicationException(rewardsProperties.getEmployeeUserIdOrPasswordMismatch());
            }
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Changes the login password for an employee.
     *
     * @param empId               Employee ID
     * @param oldEmployeePassword current password
     * @param newEmployeePassword new password
     * @return An EmployeeDTO
     */
    @Override
    public EmployeeDTO changeEmployeeLoginPassword(String empId, String oldEmployeePassword, String newEmployeePassword) {

        try {
            Optional<Employee> optionalEmployee = employeeRepository.findByEmployeeId(empId);
            if (optionalEmployee.isPresent()) {
                Employee employeeEntity = optionalEmployee.get();
                //Decoding the Password
                String decodedPassword = decodingPassword(employeeEntity.getPassword());
                //Comparing the dbDecodedOldPassword with the given new change password

                if (StringUtils.equals(decodedPassword, oldEmployeePassword)) {
                    //Checking if new password is the same as existing/old password
                    if (StringUtils.equals(decodedPassword, newEmployeePassword)) {
                        throw new ApplicationException(rewardsProperties.getOldNewPasswordSame());
                    }
                    employeeEntity.setPassword(encodingPassword(newEmployeePassword));
                    employeeEntity.setFirstTimeUser(false);
                    EmployeeDTO employeeDTO = convertEmployeeEntityToEmployeeDto(employeeEntity);

                    EmployeeDTO updatedEmployeeDTO = employeeService.updateEmployeeById(employeeDTO.getId(), employeeDTO);
                    return updatedEmployeeDTO;
                }
                throw new ApplicationException(rewardsProperties.getEmployeeUserIdOrPasswordMismatch());
            }
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable());

        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Sends a one-time password (OTP) via email
     *
     * @param empId employee ID
     */
    @Override
    public String sendOneTimePasswordMail(String empId) {
        try {
            Optional<Employee> optionalEmployee = employeeRepository.findByEmployeeId(empId);

            if (optionalEmployee.isPresent()) {
                Employee employeeEntity = optionalEmployee.get();
                Random random = new Random();
                String randomSixDigit = String.format(rewardsProperties.getOtpFormatPercentage(), random.nextInt(Integer.parseInt(rewardsProperties.getOtpNoOfDigitsBound())));
                //Setting the generated Six Digit Random Number
                employeeEntity.setOtp(randomSixDigit);
                employeeEntity.setOtpGenerationTime(System.currentTimeMillis());
                EmployeeDTO employeeDTO = convertEmployeeEntityToEmployeeDto(employeeEntity);
                //Setting the Email Details
                EmailDetails emailDetails = EmailSupport.settingEmailDetails(employeeEntity.getEmail(), rewardsProperties.getSubjectForOtpGeneration());
                //Sending the Email
                emailService.sendMailOtpGeneration(emailDetails, employeeEntity);
                EmployeeDTO updatedEmployeeDTO = employeeService.updateEmployeeById(employeeDTO.getId(), employeeDTO);
                return rewardsProperties.getEmployeeOtpSentViaMail();
            }
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable());

        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(), e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }

    }

    /**
     * Changes the employee's login password using a one-time password (OTP).
     *
     * @param empId               employee ID
     * @param oneTimePassword     The one-time password (OTP) entered by the employee.
     * @param newEmployeePassword The new password the employee wants to set.
     * @return The updated EmployeeDTO
     */
    @Override
    public EmployeeDTO changeEmployeeOtpDetails(String empId, String oneTimePassword, String newEmployeePassword) {
        try {
            Optional<Employee> optionalEmployee = employeeRepository.findByEmployeeId(empId);
            if (optionalEmployee.isPresent()) {
                Employee employeeEntity = optionalEmployee.get();
                if (StringUtils.isNotBlank(employeeEntity.getOtp()) && Objects.nonNull(employeeEntity.getOtpGenerationTime())) {
                    Long presentDate = System.currentTimeMillis();
                    Long otpGeneratedDate = employeeEntity.getOtpGenerationTime();//
                    long dateDifferenceMilliSeconds = presentDate - otpGeneratedDate;
                    //1800000 milliseconds equal to 30 minutes
                    if (dateDifferenceMilliSeconds <= 1800000) {
                        if (StringUtils.equals(oneTimePassword, employeeEntity.getOtp())) {
                            String decodedOldPassword = decodingPassword(employeeEntity.getPassword());
                            //Checking if new password is the same as existing/old password
                            if (StringUtils.equals(decodedOldPassword, newEmployeePassword)) {
                                throw new ApplicationException(rewardsProperties.getOldNewPasswordSame());
                            }
                            employeeEntity.setPassword(encodingPassword(newEmployeePassword));
                            employeeEntity.setFirstTimeUser(false);
                            employeeEntity.setOtpGenerationTime(null);
                            employeeEntity.setOtp(null);
                            EmployeeDTO employeeDTO = convertEmployeeEntityToEmployeeDto(employeeEntity);
                            EmployeeDTO updatedEmployeeDTO = employeeService.updateEmployeeById(employeeDTO.getId(), employeeDTO);
                            return updatedEmployeeDTO;

                        } else {
                            throw new ApplicationException(rewardsProperties.getEmployeeOTPMismatch());
                        }
                    } else {
                        throw new ApplicationException(rewardsProperties.getEmployeeOtpExpired());
                    }

                } else {
                    throw new ApplicationException(rewardsProperties.getEmployeeOtpAlreadyChanged());
                }

            }
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable());


        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Verifies the login details of an employee based on the provided email ID.
     *
     * @param emailId the email ID of the employee to verify. This must not be null.
     * @return a {@link LoginResponseDTO} containing the employee's details and the active nomination period (quarter or month).
     * @throws ApplicationException if the employee is not found, the nomination period has expired, or if there is a data access issue.
     * @throws DataAccessException  if there is an issue accessing the database to retrieve employee details.
     */
    @Override
    public LoginResponseDTO verifyEmployeeLoginWithEmail(String emailId) {
        try {
            Optional<Employee> optionalEmployee = employeeRepository.findByEmail(emailId);
            if (optionalEmployee.isPresent()) {
                Employee employeeEntity = optionalEmployee.get();
                return processEmployeeLogin(employeeEntity);
            }
            throw new ApplicationException(rewardsProperties.getEmployeesNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(e.getMessage());
        }
    }

    /**
     * Prepare LoginResponseDTO
     *
     * @param employeeDTO EmployeeDTO
     * @return LoginResponseDTO
     */
    private LoginResponseDTO prepareLoginResponseDTO(EmployeeDTO employeeDTO, QuarterDTO quarter, MonthDTO monthDTO, Boolean monthFlag) {
        LoginResponseDTO loginResponseDTO = new LoginResponseDTO();
        loginResponseDTO.setEmployeeDetails(employeeDTO);
        loginResponseDTO.setQuarterDetails(quarter);
        loginResponseDTO.setMonthDetails(monthDTO);
        loginResponseDTO.setMonthFlag(monthFlag);
        return loginResponseDTO;
    }

    /**
     * Processes the employee login by validating the current month against the active
     *
     * @param employeeEntity the employee entity being validated for login.
     * @return {@link LoginResponseDTO} the login response containing employee details,
     * the active quarter, month (if applicable), and whether the response is month-based.
     * @throws ApplicationException if the quarter or month is expired and the employee is not an admin,
     *                              or if any validation fails during the login process.
     */
    private LoginResponseDTO processEmployeeLogin(Employee employeeEntity) {
        QuarterDTO quarter = quarterService.fetchActiveQuarter();
        Calendar cal = Calendar.getInstance();
        cal.setTime(new Date());
        int currentMonth = cal.get(Calendar.MONTH) + 1;
        Pattern pattern = Pattern.compile(QUARTER_MONTHS_PATTERN, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(Integer.toString(currentMonth));

        if (matcher.find()) {
            // Quarter validation
            if (new Date().after(quarter.getValidTime()) && (ObjectUtils.isEmpty(employeeEntity.getIsAdmin()) || !employeeEntity.getIsAdmin())) {
                throw new ApplicationException(NOMINATIONS_FOR + quarter.getName() + IS_EXPIRED);
            }
            return prepareLoginResponseDTO(convertEmployeeEntityToEmployeeDto(employeeEntity), quarter, null, false);
        } else {
            // Month validation
            MonthDTO month = monthService.fetchActiveMonth();
            if (new Date().after(month.getValidTime()) && (ObjectUtils.isEmpty(employeeEntity.getIsAdmin()) || !employeeEntity.getIsAdmin())) {
                throw new ApplicationException(NOMINATIONS_FOR + month.getName() + IS_EXPIRED);
            }
            return prepareLoginResponseDTO(convertEmployeeEntityToEmployeeDto(employeeEntity), quarter, month, true);
        }
    }

}

