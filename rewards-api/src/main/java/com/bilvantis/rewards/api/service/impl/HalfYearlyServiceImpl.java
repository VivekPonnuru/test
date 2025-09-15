package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.HalfYearlyService;
import com.bilvantis.rewards.api.util.HalfYearlySupport;
import com.bilvantis.rewards.api.util.RewardsApiConstant;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.HalfYearly;
import com.bilvantis.rewards.dao.data.repository.HalfYearlyRepository;
import com.bilvantis.rewards.data.model.HalfYearlyDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import static com.bilvantis.rewards.api.util.HalfYearlySupport.*;
import static com.bilvantis.rewards.api.util.RewardsApiConstant.*;


@Service("halfYearlyServiceImpl")
@Slf4j
public class HalfYearlyServiceImpl implements HalfYearlyService<HalfYearlyDTO> {

    @Autowired
    private HalfYearlyRepository halfYearlyRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    @Override
    public HalfYearlyDTO createHalfYearly(HalfYearlyDTO halfYearlyDTO) {
        try {
            // Fetch existing active HalfYear
            HalfYearly activeHalfYear = halfYearlyRepository.findByIsActive(true);

            //Make existing active HalfYear inactive
            if (Objects.nonNull(activeHalfYear)) {
                activeHalfYear.setIsActive(false);
                halfYearlyRepository.save(activeHalfYear);
            }
            HalfYearly halfYearly = convertHAlfYearlyDTOToHalfYearly(halfYearlyDTO);
            return convertHAlfYearlyToHalfYearlyDTO(halfYearlyRepository.save(halfYearly));

        } catch (DataAccessException e) {
            log.error(HALF_YEARLY_SAVE_FAILED, this.getClass().getSimpleName(),

                    e.getStackTrace()[0].getMethodName(), e);
            throw new ApplicationException(HALF_YEARLY_SAVE_FAILED, e);
        }

    }

    @Override
    public List<HalfYearlyDTO> getAllHalfYears() {
        try {
            List<HalfYearly> halfYears = halfYearlyRepository.findAll();
            if (CollectionUtils.isNotEmpty(halfYears)) {
                return halfYears.stream()
                        .map(HalfYearlySupport::convertHAlfYearlyToHalfYearlyDTO)
                        .collect(Collectors.toList());
            }
            throw new ApplicationException(HALF_YEARLY_LIST_NOT_AVAILABLE);
        } catch (DataAccessException e) {
            log.error(HALF_YEARLY_LIST_NOT_AVAILABLE, this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName(), e);
            throw new ApplicationException(HALF_YEARLY_LIST_NOT_AVAILABLE, e);
        }
    }

    @Override
    public HalfYearlyDTO fetchActiveHalfYear() {
        try {
            //Fetch existing active halfYearly
            HalfYearly activeHalfYear = halfYearlyRepository.findByIsActive(true);

            //Make existing active HalfYearly inactive
            if (Objects.nonNull(activeHalfYear)) {
                return convertHAlfYearlyToHalfYearlyDTO(activeHalfYear);
            }
            throw new ResourceNotFoundException(HALF_YEARLY_NOT_FOUND);
        } catch (DataAccessException e) {
            log.error(HALF_YEARLY_NOT_FOUND, this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName(), e);
            throw new ApplicationException(HALF_YEARLY_NOT_FOUND, e);
        }
    }

    @Override
    public HalfYearlyDTO updateHalfYear(HalfYearlyDTO halfYearlyDTO) {
        HalfYearly activeHalfYear = halfYearlyRepository.findByIsActive(true);
        HalfYearly existingHalfYear = halfYearlyRepository.findById(halfYearlyDTO.getId())
                .orElseThrow(() -> new ApplicationException(HALF_YEARLY_NOT_FOUND));

        if (ObjectUtils.notEqual(activeHalfYear, existingHalfYear)) {
            activeHalfYear.setIsActive(false);
            halfYearlyRepository.save(activeHalfYear);
            existingHalfYear.setIsActive(true);
        }
        existingHalfYear.setValidTime(halfYearlyDTO.getValidTime());
        halfYearlyRepository.save(existingHalfYear);
        return convertHAlfYearlyToHalfYearlyDTO(existingHalfYear);
    }
}
