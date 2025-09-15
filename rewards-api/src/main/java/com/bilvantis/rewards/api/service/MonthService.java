package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.MonthDTO;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

public interface MonthService<I extends MonthDTO, ID extends Serializable>  {

    I createMonth(I monthDTO);
    List<I> getAllMonths();
    I updateMonth(I monthDTO);

    I fetchActiveMonth();
}
