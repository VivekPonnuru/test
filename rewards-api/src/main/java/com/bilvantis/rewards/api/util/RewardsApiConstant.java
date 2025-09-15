package com.bilvantis.rewards.api.util;

import java.util.List;

public class RewardsApiConstant {

   public static final String RATINGS_NOT_AVAILABLE = "Ratings Not Available";
   public static final String HALF_YEARLY_LIST_NOT_AVAILABLE = "HalfYearly Details not present in the system";
   public static final String HALF_YEARLY_SAVE_FAILED = "Failed to save HalfYearly";
   public static final String HALF_YEARLY_NOT_FOUND = "No active HalfYearly is available";
   public static final String LEAD_SURVEY_ALREADY_EXIST = "Already survey submitted";
   public static final String LEAD_SURVEY_NOT_AVAILABLE = "Lead Survey not available for this employee";
   public static final String MANAGER_SURVEY_ALREADY_EXIST = "Survey details already submitted";
   public static final String MANAGER_SURVEY_SAVE_ERROR_LOG = "Error occurred during saving survey details {}, {}";
   public static final String MANAGER_SURVEY_SAVE_ERROR = "Error occurred during saving survey details %s";
   public static final String MANAGER_SURVEY_GET_ERROR_LOG = "Error occurred during fetching survey details {}, {}";
   public static final String MANAGER_SURVEY_NOT_AVAILABLE = "Survey details not available for this employee";
   public static final String MANAGER_SURVEY_GET_ERROR = "Error occurred during fetching survey details %s";
   public static final  String EMPLOYEES_EXCEL_IMPORT_FAILED = "Employees excel import failed";
   public static final String  DIGITAL_ENGINEERING =  "Digital Engineering";
   public static  final String  CLOUD_DATA_ENGINEERING  = "Cloud Data Engineerings";
   public static final String DE = "DE";
   public static final String CDE = "CDE";
   public static final String EXCEL_DATA_IMPORTED_SUCCESSFULLY = "Excel data imported successfully";
   public static final String INVALID_FILE = "The file is not a valid excel file";
   public static final String ADMIN = "Admin";
   public static final String DEFAULT_PASSWORD  = "MTIzNDU2";
   public static final String EMPTY_EXCEL_SHEET = "Excel sheet is empty";
   public static  final List<String> EXCEL_HEADERS = List.of("Employee Number", "First Name", "Middle Name", "Last Name", "Full Name", "Woker Type", "Work Email", "Date Of Birth", "Gender", "Mobile Phone", "Job Title", "Reporting To", "Date Joined");
   public static final String EXCEL_IMPROPER_FORMAT = "Excel file is in improper format";
   public static final String EMPLOYEE_ID_CONSTANT= "employeeId";
}

