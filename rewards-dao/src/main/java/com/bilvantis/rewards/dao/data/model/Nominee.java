package com.bilvantis.rewards.dao.data.model;

import com.bilvantis.rewards.dao.service.util.BaseEntity;
import com.bilvantis.rewards.dao.service.util.CommonEntityListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Table(name = "nominees")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(CommonEntityListener.class)
public class Nominee extends BaseEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee nomineeEmployee;

    @ManyToOne
    @JoinColumn(name = "nominated_by")
    private Employee nominatedByEmployee;

    @ManyToOne
    @JoinColumn(name = "award_id")
    private Award award;

    @ManyToOne
    @JoinColumn(name = "quarter_id")
    private Quarter quarter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "month_id")
    private Month month;

    @Column(name = "average_rating")
    private Float averageRating;

    @Column(name = "comments")
    private String comments;
}
