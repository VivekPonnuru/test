package com.bilvantis.rewards.dao.data.model;

import com.bilvantis.rewards.dao.service.util.BaseEntity;
import com.bilvantis.rewards.dao.service.util.CommonEntityListener;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "quarter")
@AllArgsConstructor
@NoArgsConstructor
@Data
@EntityListeners(CommonEntityListener.class)
public class Quarter extends BaseEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "year")
    private String year;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "valid_time")
    private Date validTime;
}
