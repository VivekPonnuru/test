package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.LoginService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.model.LoginResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static com.bilvantis.rewards.app.service.util.LoginControllerTestSupport.createEmployeeDTOAfterChangePassword;
import static com.bilvantis.rewards.app.service.util.LoginControllerTestSupport.createLoginResponseDTO;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Login Controller Tests")
public class LoginControllerTest {

    @InjectMocks
    private LoginController loginController;

    @Mock
    private LoginService<EmployeeDTO, Long> loginService;

    @Test
    @DisplayName("Test verify Login Details")
    public void testVerifyLoginDetails() {

        //given
        String employeeId = EMPLOYEE_ID;
        String password = PASSWORD;
        LoginResponseDTO loginResponseDTO = createLoginResponseDTO();
        when(loginService.verifyEmployeeLogin(employeeId, password)).thenReturn(loginResponseDTO);

        //when
        ResponseEntity<RewardsResponseDTO> actualResponse = loginController.verifyLoginDetails(employeeId, password);

        //then
        assertNotNull(actualResponse);
        assertNotNull(actualResponse.getBody());
        assertNotNull(actualResponse.getBody().getBody());
        LoginResponseDTO actualLoginResponseDTO = (LoginResponseDTO) actualResponse.getBody().getBody();
        assertEmployeeDetails(actualLoginResponseDTO.getEmployeeDetails(), loginResponseDTO.getEmployeeDetails());
        assertEquals(loginResponseDTO.getQuarterDetails().getId(), actualLoginResponseDTO.getQuarterDetails().getId());
        assertEquals(loginResponseDTO.getQuarterDetails().getName(), actualLoginResponseDTO.getQuarterDetails().getName());
        assertEquals(loginResponseDTO.getQuarterDetails().getYear(), actualLoginResponseDTO.getQuarterDetails().getYear());
        assertEquals(loginResponseDTO.getQuarterDetails().getIsActive(), actualLoginResponseDTO.getQuarterDetails().getIsActive());
        assertEquals(loginResponseDTO.getQuarterDetails().getCreatedBy(), actualLoginResponseDTO.getQuarterDetails().getCreatedBy());
        assertEquals(loginResponseDTO.getQuarterDetails().getUpdatedBy(), actualLoginResponseDTO.getQuarterDetails().getUpdatedBy());
        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
    }

    @Test
    @DisplayName("Test change employee password")
    public void testChangeEmployeePassword() {

        //given
        String employeeId = EMPLOYEE_ID;
        String password = PASSWORD;
        String newPassword = NEW_PASSWORD;
        EmployeeDTO employeeDTO = createEmployeeDTOAfterChangePassword(newPassword);
        when(loginService.changeEmployeeLoginPassword(employeeId, password, newPassword)).thenReturn(employeeDTO);

        //when
        ResponseEntity<RewardsResponseDTO> actualResponse = loginController.changeEmployeePassword(employeeId, password, newPassword);

        //then
        assertNotNull(actualResponse);
        assertNotNull(actualResponse.getBody());
        assertNotNull(actualResponse.getBody().getBody());
        EmployeeDTO actualRewardsResponseDTO = (EmployeeDTO) actualResponse.getBody().getBody();
        assertEmployeeDetails(employeeDTO, actualRewardsResponseDTO);
        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
    }

    @Test
    @DisplayName("Test send employee one time password for forgot password")
    public void testSendEmployeeOneTimePasswordForForgotPassword() {

        //given
        String employeeId = EMPLOYEE_ID;
        when(loginService.sendOneTimePasswordMail(employeeId)).thenReturn(RESPONSE);

        //when
        ResponseEntity<RewardsResponseDTO> actualResponse = loginController.sendEmployeeOneTimePasswordForForgotPassword(employeeId);

        //then
        assertNotNull(actualResponse);
        assertNotNull(actualResponse.getBody());
        assertNotNull(actualResponse.getBody().getBody());
        assertEquals("One Time Password has sent to your mail successfully", actualResponse.getBody().getBody());
        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
    }

    @Test
    @DisplayName("Test change employee forgot password")
    public void testChangeEmployeeForgotPassword() {

        //given
        String employeeId = EMPLOYEE_ID;
        String oneTimePassword = ONE_TIME_PASSWORD;
        String newPassword = NEW_PASSWORD;
        EmployeeDTO employeeDTO = createEmployeeDTOAfterChangePassword(newPassword);
        when(loginService.changeEmployeeOtpDetails(employeeId, oneTimePassword, newPassword)).thenReturn(employeeDTO);

        //when
        ResponseEntity<RewardsResponseDTO> actualResponse = loginController.changeEmployeeForgotPassword(employeeId, oneTimePassword, newPassword);

        //then
        assertNotNull(actualResponse);
        assertNotNull(actualResponse.getBody());
        assertNotNull(actualResponse.getBody().getBody());
        EmployeeDTO actualRewardsResponseDTO = (EmployeeDTO) actualResponse.getBody().getBody();
        assertEmployeeDetails(employeeDTO, actualRewardsResponseDTO);
        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
    }

    private void assertEmployeeDetails(EmployeeDTO expectedEmployee, EmployeeDTO actualEmployee) {
        assertEquals(expectedEmployee.getId(), actualEmployee.getId());
        assertEquals(expectedEmployee.getFirstName(), actualEmployee.getFirstName());
        assertEquals(expectedEmployee.getLastName(), actualEmployee.getLastName());
        assertEquals(expectedEmployee.getEmail(), actualEmployee.getEmail());
        assertEquals(expectedEmployee.getPhoneNumber(), actualEmployee.getPhoneNumber());
        assertEquals(expectedEmployee.getTeam().getId(), actualEmployee.getTeam().getId());
        assertEquals(expectedEmployee.getEmployeeType().getId(), actualEmployee.getEmployeeType().getId());
        assertEquals(expectedEmployee.getEmployeeId(), actualEmployee.getEmployeeId());
        assertEquals(expectedEmployee.getManagerId(), actualEmployee.getManagerId());
        assertEquals(expectedEmployee.getPassword(), actualEmployee.getPassword());
        assertEquals(expectedEmployee.getIsActive(), actualEmployee.getIsActive());
        assertEquals(expectedEmployee.getIsAdmin(), actualEmployee.getIsAdmin());
        assertEquals(expectedEmployee.getFirstTimeUser(), actualEmployee.getFirstTimeUser());
        assertEquals(expectedEmployee.getOtp(), actualEmployee.getOtp());
        assertEquals(expectedEmployee.getOtpGenerationTime(), actualEmployee.getOtpGenerationTime());
        assertEquals(expectedEmployee.getCreatedBy(), actualEmployee.getCreatedBy());
        assertEquals(expectedEmployee.getUpdatedBy(), actualEmployee.getUpdatedBy());
    }

}
