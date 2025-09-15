package com.bilvantis.rewards.dao.data.model;

import com.bilvantis.rewards.dao.service.util.BaseEntity;
import com.bilvantis.rewards.dao.service.util.CommonEntityListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "lead_survey")
@AllArgsConstructor
@NoArgsConstructor
@Data
@EntityListeners(CommonEntityListener.class)
public class LeadSurvey extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "manager_id")
    private Employee managerId;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employeeId;

    @ManyToOne
    @JoinColumn(name = "half_yearly_id")
    private HalfYearly halfYearly;

    @Column(name = "mentoring")
    private Long mentoring;

    @Column(name = "inputs_feedback")
    private Long inputsFeedback;

    @Column(name = "discuss_issues")
    private Long discussIssues;

    @Column(name = "functional_technical_aspects")
    private Long functionalTechnicalAspects;

    @Column(name = "transparency")
    private Long transparency;

     @Column(name = "motivation")
    private Long motivation;

    @Column(name = "update_skills")
    private Long updateSkills;

    @Column(name = "discuss_challenges")
    private Long discussChallenges;

    @Column(name = "flexible_workhours")
    private Long flexibleWorkHours;

    @Column(name = "employee_engagement_initiatives")
    private Long employeeEngagementInitiatives;

    @Column(name = "areas_good")
    private String areasGood;

    @Column(name = "areas_enhance")
    private String areasEnhance;

    @Column(name = "comments")
    private String comments;


}
