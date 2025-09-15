package com.bilvantis.rewards.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class QuestionDTO extends BaseDTO {
    private Long id;
    private String question;
    private AwardDTO award;
}
