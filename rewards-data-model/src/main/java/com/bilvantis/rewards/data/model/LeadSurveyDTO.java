package com.bilvantis.rewards.data.model;

import com.bilvantis.rewards.data.util.OnCreate;
import com.bilvantis.rewards.data.util.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static com.bilvantis.rewards.data.util.RewardsDataModelConstants.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class LeadSurveyDTO extends BaseDTO {

    @Null(groups = OnCreate.class, message = MESSAGE_ID_ON_CREATE)
    @NotNull(groups = OnUpdate.class, message = MESSAGE_ID_ON_UPDATE)
    private Long id;

    @NotNull(message = MESSAGE_MANAGER)
    private EmployeeDTO managerId;

    @NotNull(message = MESSAGE_EMPLOYEE_ID)
    private EmployeeDTO employeeId;

    @NotNull(message = MESSAGE_HALF_YEARLY)
    private HalfYearlyDTO halfYearly;

    @NotNull(message = MESSAGE_MENTORING)
    private Long mentoring;

    @NotNull(message = MESSAGE_INPUTS_FEEDBACK)
    private Long inputsFeedback;

    @NotNull(message = MESSAGE_DISCUSS_ISSUES)
    private Long discussIssues;

    @NotNull(message = MESSAGE_FUNCTIONAL_TECHNICAL_ASPECTS)
    private Long functionalTechnicalAspects;

    @NotNull(message = MESSAGE_TRANSPERENCY)
    private Long transparency;

    @NotNull(message = MESSAGE_MOTIVATION)
    private Long motivation;

    @NotNull(message = MESSAGE_UPDATE_SKILLS)
    private Long updateSkills;

    @NotNull(message = MESSAGE_DISCUSS_CHALLENGES)
    private Long discussChallenges;

    @NotNull(message = MESSAGE_FLEXIBLE_WORK_HOURS)
    private Long flexibleWorkHours;

    @NotNull(message = MESSAGE_EMPLOYEE_ENGAGEMENT_INITIATIVES)
    private Long employeeEngagementInitiatives;

    @NotBlank(message = MESSAGE_AREAS_GOOD)
    private String areasGood;

    @NotBlank(message = MESSAGE_AREAS_ENHANCE)
    private String areasEnhance;

    private String comments;
}
