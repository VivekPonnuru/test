package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.impl.LoginServiceImpl;
import com.bilvantis.rewards.api.util.EmailDetails;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Employee;
import com.bilvantis.rewards.dao.data.repository.EmployeeRepository;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.model.LoginResponseDTO;
import com.bilvantis.rewards.data.model.MonthDTO;
import com.bilvantis.rewards.data.model.QuarterDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Date;
import java.util.Optional;

import static com.bilvantis.rewards.api.util.EmployeeTestSupport.*;
import static com.bilvantis.rewards.api.util.MonthTestSupport.createMonthDTO;
import static com.bilvantis.rewards.api.util.QuarterTestSupport.createExpiredQuarterDTO;
import static com.bilvantis.rewards.api.util.QuarterTestSupport.createQuarterDTO;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Login service Tests")
public class LoginServiceImplTest {

    @InjectMocks
    private LoginServiceImpl loginService;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private QuarterService<QuarterDTO, Long> quarterService;

    @Mock
    private MonthService<MonthDTO, Long> monthService;

    @Mock
    private RewardsProperties rewardsProperties;

    @Mock
    private EmployeeService<EmployeeDTO, Long> employeeService;

    @Mock
    private EmailService emailService;
    @Test
    @DisplayName("Test Verify Employee Login")
    public void testVerifyEmployeeLogin() {

        //given
        String empId = EMP_ID;
        Employee employee = createAdminEmployee(ID);
        EmployeeDTO employeeDTO = createAdminEmployeeDTO(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(quarterService.fetchActiveQuarter()).thenReturn(createQuarterDTO());
        when(monthService.fetchActiveMonth()).thenReturn(createMonthDTO(ID));

        //when
        LoginResponseDTO loginResponseDTO = loginService.verifyEmployeeLogin(empId, EMP_PASSWORD);

        //then
        assertEquals(1L, loginResponseDTO.getEmployeeDetails().getId());
        assertEquals("arjun", loginResponseDTO.getEmployeeDetails().getFirstName());
        assertEquals("pula", loginResponseDTO.getEmployeeDetails().getLastName());
        assertEquals("test.hello@bivantis.io", loginResponseDTO.getEmployeeDetails().getEmail());
        assertEquals("0987654321", loginResponseDTO.getEmployeeDetails().getPhoneNumber());
        assertEquals(1L, loginResponseDTO.getEmployeeDetails().getTeam().getId());
        assertEquals(1L, loginResponseDTO.getEmployeeDetails().getEmployeeType().getId());
        assertEquals("BTIN100100", loginResponseDTO.getEmployeeDetails().getEmployeeId());
        assertEquals(1L, loginResponseDTO.getEmployeeDetails().getManagerId());
        assertEquals("MTIzNDU2", loginResponseDTO.getEmployeeDetails().getPassword());
        assertTrue(loginResponseDTO.getEmployeeDetails().getIsActive());
        assertTrue(loginResponseDTO.getEmployeeDetails().getFirstTimeUser());
        assertTrue(loginResponseDTO.getEmployeeDetails().getIsAdmin());
        assertEquals("1234", loginResponseDTO.getEmployeeDetails().getOtp());
        assertEquals(12345L, loginResponseDTO.getEmployeeDetails().getOtpGenerationTime());
        assertEquals("admin", loginResponseDTO.getEmployeeDetails().getCreatedBy());
        assertEquals("admin", loginResponseDTO.getEmployeeDetails().getUpdatedBy());
        assertEquals(2L, loginResponseDTO.getQuarterDetails().getId());
        assertEquals("Q2", loginResponseDTO.getQuarterDetails().getName());
        assertEquals("2023", loginResponseDTO.getQuarterDetails().getYear());
        assertTrue(loginResponseDTO.getQuarterDetails().getIsActive());
        assertEquals("arjun", loginResponseDTO.getQuarterDetails().getCreatedBy());
        assertEquals("arjun", loginResponseDTO.getQuarterDetails().getUpdatedBy());
    }

    @Test
    @DisplayName("Test Verify Employee Login Expired")
    public void testVerifyEmployeeLoginVotingExpired() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployee(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(quarterService.fetchActiveQuarter()).thenReturn(createExpiredQuarterDTO());
        MonthDTO monthDTO = createMonthDTO(ID);
        String date = "1081157732";
        monthDTO.setValidTime(new Date(Long.parseLong(date) * 1000));
//        when(monthService.fetchActiveMonth()).thenReturn(monthDTO);
        doReturn(monthDTO).when(monthService).fetchActiveMonth();
        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> loginService.verifyEmployeeLogin(empId, EMP_PASSWORD));

        //then
        assertEquals("Nominations for Oct is expired.", exception.getMessage());
    }

    @Test
    @DisplayName("Test Verify Employee Login In correct password")
    public void testVerifyEmployeeLoginWithInCorrectPassword() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployee(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getEmployeeUserIdOrPasswordMismatch()).thenReturn("Employee id or Password doesn't match");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.verifyEmployeeLogin(empId, EMP_INCORRECT_PASSWORD));

        //then
        assertEquals("Employee id or Password doesn't match", exception.getMessage());
    }


    @Test
    @DisplayName("Test Verify Employee Login find By Employee is Empty")
    public void testVerifyEmployeeLoginWithEmpty() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.empty());
        when(rewardsProperties.getEmployeesNotAvailable()).thenReturn("Employee details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> loginService.verifyEmployeeLogin(empId, EMP_ID_77));

        //then
        assertEquals("Employee details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test Verify Employee Login DataIntegrityViolation Exception")
    public void testVerifyEmployeeLoginDataIntegrityViolationException() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenThrow(new DataIntegrityViolationException("failed to get the Employee By Id"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in verifyEmployeeLogin");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> loginService.verifyEmployeeLogin(empId, EMP_ID_77));

        //then
        assertEquals("failed to get the Employee By Id", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee login password")
    public void testChangeEmployeeLoginPassword() {

        //given
        String empId = EMP_ID;
        Long id = ID;
        Employee employee = createEmployee(id);
        EmployeeDTO employeeDTO = createEmployeeDTO(1L);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(employeeService.updateEmployeeById(eq(id), any(EmployeeDTO.class))).thenReturn(employeeDTO);

        //when
        EmployeeDTO updatedEmployeeDTO = loginService.changeEmployeeLoginPassword(empId, EMP_PASSWORD, NEW_PASSWORD);

        //then
        assertEquals(1L, updatedEmployeeDTO.getId());
        assertEquals("arjun", updatedEmployeeDTO.getFirstName());
        assertEquals("pula", updatedEmployeeDTO.getLastName());
        assertEquals("test.hello@bivantis.io", updatedEmployeeDTO.getEmail());
        assertEquals("0987654321", updatedEmployeeDTO.getPhoneNumber());
        assertEquals(1L, updatedEmployeeDTO.getTeam().getId());
        assertEquals(1L, updatedEmployeeDTO.getEmployeeType().getId());
        assertEquals("BTIN100100", updatedEmployeeDTO.getEmployeeId());
        assertEquals(1L, updatedEmployeeDTO.getManagerId());
        assertEquals("0002", updatedEmployeeDTO.getPassword());
        assertTrue(updatedEmployeeDTO.getIsActive());
        assertFalse(updatedEmployeeDTO.getFirstTimeUser());
        assertFalse(updatedEmployeeDTO.getIsAdmin());
        assertEquals("678819", updatedEmployeeDTO.getOtp());
        assertEquals(1698933920090L, updatedEmployeeDTO.getOtpGenerationTime());
        assertEquals("admin", updatedEmployeeDTO.getCreatedBy());
        assertEquals("admin", updatedEmployeeDTO.getUpdatedBy());
    }

    @Test
    @DisplayName("Test change employee login new password as old password")
    public void testChangeEmployeeLoginNewPasswordAsOldPassword() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployee(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getOldNewPasswordSame()).thenReturn("Old Password and New Password cannot be same.");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeLoginPassword(empId, EMP_PASSWORD, EMP_PASSWORD));

        //then
        assertEquals("Old Password and New Password cannot be same.", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee login Employee UserId and Password Mismatch")
    public void testChangeEmployeeLoginEmployeeUserIdAndPasswordMismatch() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployee(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getEmployeeUserIdOrPasswordMismatch()).thenReturn("Employee id or Password doesn't match");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeLoginPassword(empId, EMP_INCORRECT_PASSWORD, NEW_PASSWORD));

        //then
        assertEquals("Employee id or Password doesn't match", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee login get Employee as empty")
    public void testChangeEmployeeLoginGetEmployeeEmpty() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.empty());
        when(rewardsProperties.getEmployeesNotAvailable()).thenReturn("Employee details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeLoginPassword(empId, EMP_INCORRECT_PASSWORD, NEW_PASSWORD));

        //then
        assertEquals("Employee details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee login DataIntegrityViolation Exception")
    public void testChangeEmployeeLoginDataIntegrityViolationException() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenThrow(new DataIntegrityViolationException("Failed get the employee by Id"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in changeEmployeeLoginPassword");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeLoginPassword(empId, EMP_PASSWORD, NEW_PASSWORD));

        //then
        assertEquals("Failed get the employee by Id", exception.getMessage());
    }

    @Test
    @DisplayName("Test sendOneTimePasswordMail")
    public void testSendOneTimePasswordMail() {

        //given
        String empId = EMP_ID;
        Long id = ID;
        Employee employee = createEmployee(id);
        EmployeeDTO employeeDTO = createEmployeeDTO(id);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getOtpFormatPercentage()).thenReturn("%06d");
        when(rewardsProperties.getOtpNoOfDigitsBound()).thenReturn("999999");
        when(rewardsProperties.getSubjectForOtpGeneration()).thenReturn("Otp Request for Forgot Password");
        doNothing().when(emailService).sendMailOtpGeneration(any(EmailDetails.class), any(Employee.class));
        when(employeeService.updateEmployeeById(eq(id), any(EmployeeDTO.class))).thenReturn(employeeDTO);
        when(rewardsProperties.getEmployeeOtpSentViaMail()).thenReturn("One Time Password has sent to your mail successfully");

        //when
        String result = loginService.sendOneTimePasswordMail(empId);

        //then
        assertEquals("One Time Password has sent to your mail successfully", result);
    }

    @Test
    @DisplayName("Test send One Time Password Mail get Employee as Empty")
    public void testSendOneTimePasswordMailGetEmployeeAsEmpty() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.empty());
        when(rewardsProperties.getEmployeesNotAvailable()).thenReturn("Employee details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> loginService.sendOneTimePasswordMail(empId));

        //then
        assertEquals("Employee details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test send One Time Password Mail get Employee as Empty")
    public void testSendOneTimePasswordMailException() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenThrow(new DataIntegrityViolationException("Failed to get the employee by Id"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in sendOneTimePasswordMail");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> loginService.sendOneTimePasswordMail(empId));

        //then
        assertEquals("Failed to get the employee by Id", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee Otp Details")
    public void testChangeEmployeeOtpDetails() {

        //given
        String empId = EMP_ID;
        Long id = ID;
        Employee employee = createEmployeeForOtpDetails(id);
        EmployeeDTO employeeDTO = createEmployeeDTOForOtpDetails(id);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(employeeService.updateEmployeeById(eq(employeeDTO.getId()), any(EmployeeDTO.class))).thenReturn(employeeDTO);

        //when
        EmployeeDTO updatedEmployeeDTO = loginService.changeEmployeeOtpDetails(empId, ONE_TIME_PASSWORD, NEW_PASSWORD);

        //then
        assertNotNull(updatedEmployeeDTO);
        assertEquals(1L, updatedEmployeeDTO.getId());
        assertEquals("arjun", updatedEmployeeDTO.getFirstName());
        assertEquals("pula", updatedEmployeeDTO.getLastName());
        assertEquals("test.hello@bivantis.io", updatedEmployeeDTO.getEmail());
        assertEquals("0987654321", updatedEmployeeDTO.getPhoneNumber());
        assertEquals(1L, updatedEmployeeDTO.getTeam().getId());
        assertEquals(1L, updatedEmployeeDTO.getEmployeeType().getId());
        assertEquals("BTIN100100", updatedEmployeeDTO.getEmployeeId());
        assertEquals(1L, updatedEmployeeDTO.getManagerId());
        assertEquals("0002", updatedEmployeeDTO.getPassword());
        assertTrue(updatedEmployeeDTO.getIsActive());
        assertFalse(updatedEmployeeDTO.getFirstTimeUser());
        assertFalse(updatedEmployeeDTO.getIsAdmin());
        assertNull(updatedEmployeeDTO.getOtp());
        assertNull(updatedEmployeeDTO.getOtpGenerationTime());
        assertEquals("admin", updatedEmployeeDTO.getCreatedBy());
        assertEquals("admin", updatedEmployeeDTO.getUpdatedBy());
    }

    @Test
    @DisplayName("Test change employee Otp Details Old and new password same")
    public void testChangeEmployeeOtpDetailsOldAndNewPasswordSame() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployeeForOtpDetails(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getOldNewPasswordSame()).thenReturn("Old Password and New Password cannot be same.");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeOtpDetails(empId, ONE_TIME_PASSWORD, EMP_PASSWORD));

        //then
        assertEquals("Old Password and New Password cannot be same.", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee OTP and One Time Password Mismatch")
    public void testChangeEmployeeOtpDetailsOTPAndOneTimePasswordMismatch() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployeeForOtpMismatch(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getEmployeeOTPMismatch()).thenReturn("The OTP entered is incorrect.");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeOtpDetails(empId, ONE_TIME_PASSWORD, EMP_PASSWORD));

        //then
        assertEquals("The OTP entered is incorrect.", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee Otp details expire time limit")
    public void testChangeEmployeeOtpDetailsExpireTimeLimit() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployee(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getEmployeeOtpExpired()).thenReturn("One Time Password got expired");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeOtpDetails(empId, ONE_TIME_PASSWORD, EMP_PASSWORD));

        //then
        assertEquals("One Time Password got expired", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee Otp details generation time null")
    public void testChangeEmployeeOtpDetailsGenerationTimeNull() {

        //given
        String empId = EMP_ID;
        Employee employee = createEmployeeForOtpDetailsOtpGenerationNull(ID);
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.of(employee));
        when(rewardsProperties.getEmployeeOtpAlreadyChanged()).thenReturn("Previous Forgot Password change has been successfully done, please contact Administrator for further details");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeOtpDetails(empId, ONE_TIME_PASSWORD, EMP_PASSWORD));

        //then
        assertEquals("Previous Forgot Password change has been successfully done, please contact Administrator for further details", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee Otp details get employee as empty")
    public void testChangeEmployeeOtpDetailsEmployeeAsEmpty() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenReturn(Optional.empty());
        when(rewardsProperties.getEmployeesNotAvailable()).thenReturn("Employee details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeOtpDetails(empId, ONE_TIME_PASSWORD, EMP_PASSWORD));

        //then
        assertEquals("Employee details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test change employee Otp details DataIntegrityViolation Exception")
    public void testChangeEmployeeOtpDetailsDataIntegrityViolationException() {

        //given
        String empId = EMP_ID;
        when(employeeRepository.findByEmployeeId(empId)).thenThrow(new DataIntegrityViolationException("Failed get the employee by Id"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in changeEmployeeOtpDetails");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class,
                () -> loginService.changeEmployeeOtpDetails(empId, ONE_TIME_PASSWORD, EMP_PASSWORD));

        //then
        assertEquals("Failed get the employee by Id", exception.getMessage());
    }


}
