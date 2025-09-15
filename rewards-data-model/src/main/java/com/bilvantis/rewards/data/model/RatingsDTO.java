package com.bilvantis.rewards.data.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RatingsDTO extends BaseDTO{

    private Long id;

    private String name;

    private Long value;
}
