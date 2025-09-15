package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.MonthService;
import com.bilvantis.rewards.api.util.MonthSupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Month;
import com.bilvantis.rewards.dao.data.repository.MonthRepository;
import com.bilvantis.rewards.data.model.MonthDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.service.RewardApiConstant.QUARTER_MONTHS_PATTERN;

@Service("monthServiceImpl")
@Slf4j
public class MonthServiceImpl implements MonthService<MonthDTO, Long> {

    @Autowired
    private MonthRepository monthRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Override
    public MonthDTO createMonth(MonthDTO monthDTO) {
        try {
            // Fetch existing active quarter
            Month activeMonth = monthRepository.findByIsActive(true);

            //Make existing active quarter inactive
            if (Objects.nonNull(activeMonth)){
                activeMonth.setIsActive(false);
                monthRepository.save(activeMonth);
            }
            Month month = MonthSupport.convertMonthDtoToMonthEntity(monthDTO);
            return MonthSupport.convertMonthEntityToMonthDto(monthRepository.save(month));

        }catch (DataAccessException e){
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getMonthSaveFailed(), e);
        }
    }

    @Override
    public List<MonthDTO> getAllMonths() {
        try {
            List<Month> months = monthRepository.findAll();
            months = months.stream().filter(m -> !m.getId().toString().matches(
                    QUARTER_MONTHS_PATTERN)).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(months)) {
                return months.stream()
                        .map(MonthSupport::convertMonthEntityToMonthDto)
                        .collect(Collectors.toList());
            }
             throw new ApplicationException(rewardsProperties.getMonthsNotAvailable());
        }catch (DataAccessException e){
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getMonthsNotAvailable(), e);
        }
    }
    @Override
    public MonthDTO fetchActiveMonth() {
       try {
           //Fetch existing active month
           Month activeMonth = monthRepository.findByIsActive(true);

           //Make existing active month inactive
           if (Objects.nonNull(activeMonth)) {
               return MonthSupport.convertMonthEntityToMonthDto(activeMonth);
           }
           throw new ResourceNotFoundException(rewardsProperties.getMonthNotActive());
       }catch (DataAccessException e){
           log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                   e.getStackTrace()[0].getMethodName()),e);
           throw new ApplicationException(rewardsProperties.getMonthNotActive(), e);
       }
    }

    @Override
    public MonthDTO updateMonth(MonthDTO monthDTO) {
        Month activeMonth = monthRepository.findByIsActive(true);
        Month existingMonth = monthRepository.findById(monthDTO.getId())
                    .orElseThrow(() -> new ApplicationException(String.format(rewardsProperties.getMonthsNotAvailable())));
        if (!ObjectUtils.equals(activeMonth, existingMonth)) {
            activeMonth.setIsActive(false);
            monthRepository.save(activeMonth);
            existingMonth.setIsActive(true);
        }
            existingMonth.setValidTime(monthDTO.getValidTime());
            monthRepository.save(existingMonth);
            return MonthSupport.convertMonthEntityToMonthDto(existingMonth);
    }
}
