package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.impl.MonthServiceImpl;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Month;
import com.bilvantis.rewards.dao.data.repository.MonthRepository;
import com.bilvantis.rewards.data.model.MonthDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.bilvantis.rewards.api.util.MonthTestSupport.*;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.ID;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.ID_2;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
@DisplayName("Month Service Tests")
public class MonthServiceImplTest {

    @InjectMocks
    private MonthServiceImpl monthService;

    @Mock
    private MonthRepository monthRepository;

    @Mock
    private RewardsProperties rewardsProperties;

    @Test
    @DisplayName("")
    public  void testCreateMonth(){

        //given
        Month activeMonth = createMonth(ID);
        when(monthRepository.findByIsActive(true)).thenReturn(activeMonth);
        Month saveMonth = createMonth(ID);
        when(monthRepository.save(any(Month.class))).thenReturn(saveMonth);
        MonthDTO monthDTO = createMonthDTO(ID);

        //when
        MonthDTO createdMonth = monthService.createMonth(monthDTO);

        //then
        assertEquals(1L, createdMonth.getId());
        assertEquals("Jun", createdMonth.getName());
        assertEquals("SYSTEM", createdMonth.getCreatedBy());
        assertEquals("SYSTEM", createdMonth.getUpdatedBy());
        assertTrue(createdMonth.getIsActive());
        verify(monthRepository, times(2)).save(any(Month.class));
    }
    @Test
    @DisplayName("Test create month DataIntegrityViolation Exception")
    public void testCreateMonthDataIntegrityViolationException() {

        //given
        MonthDTO monthDTO = createMonthDTO(ID);
        Month month = createMonth(ID);
        when(monthRepository.findByIsActive(true)).thenReturn(month);
        when(monthRepository.save(month)).thenThrow(new DataIntegrityViolationException(" create month failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in createMonth");
        when(rewardsProperties.getMonthSaveFailed()).thenReturn("Failed to save Month");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> monthService.createMonth(monthDTO));

        //then
        assertEquals("Failed to save Month", exception.getMessage());
    }
    @Test
    @DisplayName("Test get all months")
    public void testGetAllMonths() {

        //given
        Month month = createMonth(ID_2);
        when(monthRepository.findAll()).thenReturn(Collections.singletonList(month));

        //when
        List<MonthDTO> monthDTOList = monthService.getAllMonths();

        //then
        assertEquals(1, monthDTOList.size());
        assertEquals(2L, monthDTOList.get(0).getId());
        assertEquals("Jun", monthDTOList.get(0).getName());
        assertEquals("SYSTEM", monthDTOList.get(0).getCreatedBy());
        assertEquals("SYSTEM", monthDTOList.get(0).getUpdatedBy());
        assertTrue(monthDTOList.get(0).getIsActive());
    }

    @Test
    @DisplayName("Test get all months with empty result")
    public void testGetAllMonthsEmptyResult() {

        //given
        when(monthRepository.findAll()).thenReturn(Collections.emptyList());
        when(rewardsProperties.getMonthsNotAvailable()).thenReturn("Month Details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> monthService.getAllMonths());

        //then
        assertEquals("Month Details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all months DataIntegrityViolation Exception")
    public void testGetAllMonthsDataIntegrityViolationException() {

        //given
        when(monthRepository.findAll()).thenThrow(new DataIntegrityViolationException("Month details not present in the system"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in getAllMonths");
        when(rewardsProperties.getMonthsNotAvailable()).thenReturn("Month details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> monthService.getAllMonths());

        //then
        assertEquals("Month details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test update Month")
    public  void testUpdateMonth(){

        //given
        Month month = createMonth(ID);
        when(monthRepository.findByIsActive(true)).thenReturn(month);
        when(monthRepository.findById(ID)).thenReturn(Optional.of(existingMonth(ID)));
        when(monthRepository.save(any(Month.class))).thenReturn(createMonth(ID));

        //when
        MonthDTO monthDTO = monthService.updateMonth(createMonthDTO(ID));

        //then
        assertEquals(1L, monthDTO.getId());
        assertEquals("Jul", monthDTO.getName());
        assertEquals("SYSTEM", monthDTO.getUpdatedBy());
        assertEquals("SYSTEM", monthDTO.getCreatedBy());
        assertTrue(monthDTO.getIsActive());
    }

    @Test
    @DisplayName("Test fetch active month when active month exists")
    public void testFetchActiveMonthDetails() {

        //given
        Month month = createMonth(ID);
        when(monthRepository.findByIsActive(true)).thenReturn(month);

        //when
        MonthDTO monthDTO = monthService.fetchActiveMonth();

        //then
        assertEquals(1L, monthDTO.getId());
        assertEquals("Jun", monthDTO.getName());
        assertEquals("SYSTEM", monthDTO.getUpdatedBy());
        assertEquals("SYSTEM", monthDTO.getCreatedBy());
        assertTrue(monthDTO.getIsActive());

    }

    @Test
    @DisplayName("Test fetch active month when no active month exists")
    public void testFetchActiveMonthDetailsResourceNotFoundException() {

        //given
        when(monthRepository.findByIsActive(true)).thenReturn(null);
        when(rewardsProperties.getMonthNotActive()).thenReturn("No active month is available");

        //when
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> monthService.fetchActiveMonth());

        //then
        assertEquals("No active month is available", exception.getMessage());
    }

    @Test
    @DisplayName("Test fetch active month when DataIntegrityViolation Exception")
    public void testFetchActiveMonthDataIntegrityViolationException() {

        //given
        when(monthRepository.findByIsActive(true)).thenThrow(new DataIntegrityViolationException("No active month is available"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in fetchActiveMonth");
        when(rewardsProperties.getMonthNotActive()).thenReturn("No active month is available");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> monthService.fetchActiveMonth());

        //then
        assertEquals("No active month is available", exception.getMessage());
    }

    @Test
    @DisplayName("Test update Month not available")
    public  void testUpdateMonthNotAvailable(){

        //given
        when(rewardsProperties.getMonthsNotAvailable()).thenReturn("Month details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> monthService.updateMonth(createMonthDTO(ID)));

        //then
        assertEquals("Month details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test updating same month as active")
    public  void testUpdatingSameActiveMonth(){

        //given
        Month month = createMonth(ID);
        when(monthRepository.findByIsActive(true)).thenReturn(month);
        when(monthRepository.findById(ID)).thenReturn(Optional.of(createMonth(ID)));
        when(monthRepository.save(any(Month.class))).thenReturn(createMonth(ID));

        //when
        MonthDTO monthDTO = monthService.updateMonth(createMonthDTO(ID));

        //then
        assertEquals(1L, monthDTO.getId());
        assertEquals("Jun", monthDTO.getName());
        assertEquals("SYSTEM", monthDTO.getUpdatedBy());
        assertEquals("SYSTEM", monthDTO.getCreatedBy());
        assertTrue(monthDTO.getIsActive());
    }
}
