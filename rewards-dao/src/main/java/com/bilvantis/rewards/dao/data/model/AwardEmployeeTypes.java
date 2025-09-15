package com.bilvantis.rewards.dao.data.model;

import com.bilvantis.rewards.dao.service.util.BaseEntity;
import com.bilvantis.rewards.dao.service.util.CommonEntityListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@EntityListeners(CommonEntityListener.class)
@Table(name = "award_employee_types")
public class AwardEmployeeTypes extends BaseEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "eligible_employee_type_id")
    private EmployeeType eligibleEmployeeType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nominee_employee_type_id")
    private EmployeeType nomineeEmployeeType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "award_id")
    private Award award;

}
