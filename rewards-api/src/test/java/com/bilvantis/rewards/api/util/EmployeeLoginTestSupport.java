package com.bilvantis.rewards.api.util;

public class EmployeeLoginTestSupport {


    public static EmailDetails createEmailDetails(String mailId, String subject) {
        EmailDetails emailDetails = new EmailDetails();
        emailDetails.setRecipient("test.hello@bilvantis.io");
        emailDetails.setSubject(" Otp Request for Forgot Password");
        return emailDetails;
    }
}
