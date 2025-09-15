package com.bilvantis.rewards.data.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class HalfYearlyDTO extends BaseDTO{

    private Long id;

    private String name;

    private Date validTime;

}
