package com.bilvantis.rewards.api.service;

import org.springframework.beans.factory.annotation.Value;

public class RewardApiConstant {

    public static final Long AWARD_ID_1 = 1L;
    public static final Long AWARD_ID_2 = 2L;
    public static final String CONTENT_DISPOSITION = "Content-Disposition";
    public static final String SERIAL_NUMBER = "S.No";
    public static final String EMPLOYEE_ID = "Employee Id";
    public static final String EMPLOYEE_NAME = "Employee Name";
    public static final String AWARD_NAME = "Award Name";
    public static final String QUARTER_NAME = "Quarter Name";
    public static final String CREATED_BY = "Created By";
    public static final String UPDATED_BY = "Updated By";
    public static final String NOMINATED_BY = "Nominated By";
    public static final String AVERAGE_RATING = "Average Rating";
    public static final String COMMENTS = "Comments";
    public static final String APPLICATION = "application/octet-stream";
    public static final String REWARDS_NOMINEES = "attachment; filename=Rewards_Nominees.xlsx";
    public static final String REWARDS_AWARDEES = "attachment; filename=Rewards_Awardees.xlsx";

    public static final String REWARDS_LEAD_SURVEY = "attachment; filename=Rewards_LeadSurvey.xlsx";

    public static final String REWARDS_MANAGER_SURVEY = "attachment; filename=Rewards_ManagerSurvey.xlsx";

    public static final String AWARDEES_RECORDS = "Awardees Records";
    public static final String NOMINEES_RECORDS = "Nominees Records";

    public static final String LEAD_SURVEY_RECORDS = "Lead Survey Records";

    public static final String MANAGER_SURVEY_RECORDS = "Manager Survey Records";

    public static final Integer ZERO = 0;
    public static final Integer ONE = 1;
    public static final Integer TWO = 2;
    public static final Integer THREE = 3;
    public static final Integer FOUR = 4;
    public static final Integer FIVE = 5;
    public static final Integer SIX = 6;
    public static final Integer SEVEN =7;
    public static final Integer EIGHT =8;

    public static final Integer NINE =9;
    public static final Integer ELEVEN =11;
    public static final Integer TWELVE =12;
    public static final Integer THIRTEEN =13;
    public static final Integer FOURTEEN =14;

    public static final Integer FIFTEEN =15;
    public static final Integer SIXTEEN=16;
    public static final Integer SEVENTEEN=17;
    public static final Integer EIGHTEEN=18;
    public static final Integer NINETEEN=19;
    public static final Short TEN = 10;
    public static final String QUARTERLY = "Quarterly";
    public static final String MONTHLY = "Monthly";
    public static final String BEST_TEAM = "Best Team";
    public static final String TEAM = "Team Name";
    @Value("${employee.not-found}")
    public static String EMPLOYEE_NOT_AVAILABLE_FOR_ID;
    @Value("${employee.id-mismatch}")
    public static String EMPLOYEE_ID_MIS_MATCH;

    public static final String MONTH = "Month";
    public static final String YEAR = "Year";

    public static final String QUARTER_MONTHS_PATTERN = "(?<=_|\\b)(1|4|7|10)(?=_|\\b)";

    public static final String MENTORING = "Mentoring";

    public static final String INPUTS_FEEDBACK = "Inputs Feedback";

    public static final String  DISCUSS_ISSUES = "Discuss Issues";

    public static final String FUNCTIONAL_TECHNICAL_ASPECTS = "Functional Technical Aspects";

    public static final String  TRANSPARENCY = "Transparency";

    public static final String  MOTIVATION = "Motivation";
    public static final String  UPDATE_SKILLS = "Update Skills";
    public static final String  DISCUSS_CHALLENGES = "Discuss Challenges";
    public static final String  FLEXIBLE_WORKHOURS = "Flexible WorkHours";
    public static final String  EMPLOYEE_ENGAGEMENT_INITIATIVES = "Employee Engagement Initiatives";

    public static final String  AREAS_GOOD = "Areas Good";

    public static final String  AREAS_ENHANCE = "Areas Enhance";
    public static final String  MANAGER_NAME = "Manager Name";

    public static final String  HALF_YEARLY_NAME = "HalfYearly Name";

    public static final String  IS_EXPIRED = " is expired.";

    public static final String  NOMINATIONS_FOR = "Nominations for ";

}
