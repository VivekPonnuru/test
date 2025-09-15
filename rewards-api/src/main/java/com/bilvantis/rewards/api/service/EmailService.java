package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.util.EmailDetails;
import com.bilvantis.rewards.dao.data.model.Employee;


public interface EmailService {
    void sendMailOtpGeneration(EmailDetails emailDetails, Employee employeeEntity);
}
