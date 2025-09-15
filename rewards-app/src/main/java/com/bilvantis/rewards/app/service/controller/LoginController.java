package com.bilvantis.rewards.app.service.controller;


import com.bilvantis.rewards.api.service.LoginService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.RewardsRequestResponseBuilder;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/login")
@Validated
public class LoginController {

    @Autowired
    @Qualifier("loginServiceImpl")
    private LoginService<EmployeeDTO, Long> loginService;

    @GetMapping
    public ResponseEntity<RewardsResponseDTO> verifyLoginDetails(@NotNull @RequestParam String employeeId,
                                                                 @NotNull @RequestParam String password) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                loginService.verifyEmployeeLogin(employeeId, password), null, null, null, null,
                RewardAppConstant.SUCCESS), HttpStatus.OK);

    }

    @PostMapping("/changePassword")
    public ResponseEntity<RewardsResponseDTO> changeEmployeePassword(@NotNull @RequestParam String employeeId,
                                                                     @NotNull @RequestParam String oldEmployeePassword, @NotNull @RequestParam String newEmployeePassword) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                loginService.changeEmployeeLoginPassword(employeeId, oldEmployeePassword, newEmployeePassword), null, null,
                null, null, RewardAppConstant.SUCCESS), HttpStatus.OK);

    }

    @PostMapping("/sendOneTimePassword")
    public ResponseEntity<RewardsResponseDTO> sendEmployeeOneTimePasswordForForgotPassword(@NotNull @RequestParam String employeeId) {

        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                loginService.sendOneTimePasswordMail(employeeId), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);

    }

    @PostMapping("/forgotPassword")
    public ResponseEntity<RewardsResponseDTO> changeEmployeeForgotPassword(@NotNull @RequestParam String employeeId, @NotNull @RequestParam String OneTimePassword, @NotNull @RequestParam String newEmployeePassword) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(loginService.changeEmployeeOtpDetails(employeeId, OneTimePassword, newEmployeePassword), null, null, null, null, RewardAppConstant.SUCCESS),
                HttpStatus.OK);

    }

    /**
     * Verifies the login details of an employee based on the provided email ID.
     *
     * @param emailId the email ID of the employee whose login details need to be verified.
     *                This parameter must not be null.
     * @return a {@link ResponseEntity} containing the {@link RewardsResponseDTO} with the
     * result of the verification. If successful, the response will have the HTTP
     * status {@link HttpStatus#OK}.
     */
    @GetMapping("/email")
    public ResponseEntity<RewardsResponseDTO> verifyLoginDetailsWithEmail(@NotNull @RequestParam String emailId) {
        return new ResponseEntity<>(RewardsRequestResponseBuilder.buildResponseDTO(
                loginService.verifyEmployeeLoginWithEmail(emailId), null, null, null, null,
                RewardAppConstant.SUCCESS), HttpStatus.OK);
    }

}
