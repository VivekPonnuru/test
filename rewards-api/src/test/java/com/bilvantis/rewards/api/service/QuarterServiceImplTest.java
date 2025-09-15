package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.impl.QuarterServiceImpl;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Quarter;
import com.bilvantis.rewards.dao.data.repository.QuarterRepository;
import com.bilvantis.rewards.data.model.QuarterDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.bilvantis.rewards.api.util.QuarterTestSupport.*;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Quarter Service Tests")
public class QuarterServiceImplTest {

    @InjectMocks
    private QuarterServiceImpl quarterService;

    @Mock
    private QuarterRepository quarterRepository;

    @Mock
    private RewardsProperties rewardsProperties;


    @Test
    @DisplayName("Test get all quarters")
    public void testGetAllQuarters() {

        // given
        Quarter quarter = createQuarter(QUARTER_ID_1);
        List<Quarter> mockQuarters = Collections.singletonList(quarter);
        when(quarterRepository.findAll()).thenReturn(mockQuarters);

        // when
        List<QuarterDTO> quarterDTOList = quarterService.getAllQuarters();

        // then
        assertEquals(1, quarterDTOList.size());
        assertEquals(1L, quarterDTOList.get(0).getId());
        assertEquals("Q2", quarterDTOList.get(0).getName());
        assertEquals("2023", quarterDTOList.get(0).getYear());
        assertTrue(quarterDTOList.get(0).getIsActive());
        assertEquals("arjun", quarterDTOList.get(0).getCreatedBy());
        assertEquals("arjun", quarterDTOList.get(0).getUpdatedBy());
    }

    @Test
    @DisplayName("Test get all quarters with empty result")
    public void testGetAllQuartersEmptyResult() {

        //given
        when(quarterRepository.findAll()).thenReturn(Collections.emptyList());
        when(rewardsProperties.getQuartersNotAvailable()).thenReturn("Quarter details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.getAllQuarters());

        //then
        assertEquals("Quarter details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all quarters Exception scenario")
    public void testGetAllQuartersDataIntegrityViolationException() {

        //given
        when(quarterRepository.findAll()).thenThrow(new DataIntegrityViolationException("Quarter details not present in the system"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in getAllQuarters");
        when(rewardsProperties.getQuartersNotAvailable()).thenReturn("Quarter details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.getAllQuarters());

        //then
        assertEquals("Quarter details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test get quarter by ID")
    public void testGetQuarterById() {

        //given
        Long quarterId = QUARTER_ID_1;
        Quarter mockQuarter = createQuarter(quarterId);
        when(quarterRepository.findById(quarterId)).thenReturn(Optional.of(mockQuarter));

        //when
        QuarterDTO quarterDTO = quarterService.getQuarterById(quarterId);

        //then
        assertEquals(1L, quarterDTO.getId());
        assertEquals("Q2", quarterDTO.getName());
        assertEquals("arjun", quarterDTO.getCreatedBy());
        assertEquals("2023", quarterDTO.getYear());
        assertEquals("arjun", quarterDTO.getUpdatedBy());
    }

    @Test
    @DisplayName("Test get quarter by ID with NULL")
    public void testGetQuarterByIdNull() {

        //given
        when(rewardsProperties.getQuarterIdNotNull()).thenReturn("Quarter id should not be null or empty");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.getQuarterById(null));

        //then
        assertEquals("Quarter id should not be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Test get quarter by ID not available")
    public void testGetQuarterByIdNotAvailable() {

        //given
        Long quarterId = QUARTER_ID_55;
        when(quarterRepository.findById(quarterId)).thenReturn(Optional.empty());
        when(rewardsProperties.getQuarterNotAvailableForId()).thenReturn("Quarter is not available for given id: 55");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.getQuarterById(quarterId));

        //then
        assertEquals("Quarter is not available for given id: 55", exception.getMessage());
    }

    @Test
    @DisplayName("Test get quarter by ID with non-existent quarter")
    public void testGetQuarterByIdDataIntegrityViolationException() {

        //given
        Long quarterId = QUARTER_ID_88;
        when(quarterRepository.findById(quarterId)).thenThrow(new DataIntegrityViolationException("Quarter details not present in the system"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in getQuarterById");
        when(rewardsProperties.getQuartersNotAvailable()).thenReturn("Quarter details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.getQuarterById(quarterId));

        //then
        assertEquals("Quarter details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test create quarter")
    public void testCreateQuarter() {

        //given
        Quarter activeQuarter = createQuarter(QUARTER_ID_1);
        when(quarterRepository.findByIsActive(true)).thenReturn(activeQuarter);
        Quarter savedQuarter = createQuarter(QUARTER_ID_1);
        when(quarterRepository.save(any(Quarter.class))).thenReturn(savedQuarter);
        QuarterDTO mockQuarterDTO = createQuarterDTO(QUARTER_ID_1);

        //when
        QuarterDTO createdQuarter = quarterService.createQuarter(mockQuarterDTO);

        //then
        assertEquals("Q2", createdQuarter.getName());
        assertEquals("arjun", createdQuarter.getCreatedBy());
        assertEquals("2023", createdQuarter.getYear());
        assertEquals("arjun", createdQuarter.getUpdatedBy());
        assertEquals("arjun", createdQuarter.getCreatedBy());
        assertEquals("2023", createdQuarter.getYear());
        verify(quarterRepository, times(2)).save(any(Quarter.class));
    }

    @Test
    @DisplayName("Test create quarter DataIntegrityViolationException")
    public void testCreateQuarterDataIntegrityViolationException() {

        //given
        QuarterDTO mockQuarterDTO = createQuarterDTO(QUARTER_ID_1);
        Quarter activeQuarter = createQuarter(QUARTER_ID_1);
        when(quarterRepository.findByIsActive(true)).thenReturn(activeQuarter);
        when(quarterRepository.save(activeQuarter)).thenThrow(new DataIntegrityViolationException(" create quarter failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in createQuarter");
        when(rewardsProperties.getQuarterSaveFailed()).thenReturn("Failed to save Quarter");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.createQuarter(mockQuarterDTO));

        //then
        assertEquals("Failed to save Quarter", exception.getMessage());
    }

    @Test
    @DisplayName("Test update quarter")
    public void testUpdateQuarter() {

        //given
        Long quarterId = QUARTER_ID_1;
        QuarterDTO mockQuarterDTO = createQuarterDTO(quarterId);
        Quarter existingQuarter = existingQuarter(QUARTER_ID_55);
        when(quarterRepository.findById(quarterId)).thenReturn(Optional.of(existingQuarter));
        when(quarterRepository.save(Mockito.any(Quarter.class))).thenReturn(existingQuarter);

        //when
        QuarterDTO updatedQuarter = quarterService.updateQuarter(quarterId, mockQuarterDTO);

        //then
        assertEquals(1L, updatedQuarter.getId());
        assertEquals("Q2", updatedQuarter.getName());
        assertEquals("arjun", updatedQuarter.getCreatedBy());
        assertEquals("arjun", updatedQuarter.getUpdatedBy());
        assertTrue(updatedQuarter.getIsActive());
    }

    @Test
    @DisplayName("Test update quarter with ID mismatch")
    public void testUpdateQuarterWithIdMismatch() {

        //given
        QuarterDTO mockQuarterDTO = createQuarterMismatchDTO(QUARTER_ID_55);
        when(rewardsProperties.getQuarterIdMismatch()).thenReturn("Quarter id given in URL 1 and payload 55 should match");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.updateQuarter(QUARTER_ID_1, mockQuarterDTO));

        //then
        assertEquals("Quarter id given in URL 1 and payload 55 should match", exception.getMessage());
    }

    @Test
    @DisplayName("Test update quarter Exception scenario")
    public void testUpdateQuarterDataIntegrityViolationException() {

        //given
        Long quarterId = QUARTER_ID_1;
        QuarterDTO mockQuarterDTO = createQuarterDTO(quarterId);
        Quarter quarter = createQuarter(quarterId);
        when(quarterRepository.findById(quarterId)).thenReturn(Optional.of(quarter));
        when(quarterRepository.save(quarter)).thenThrow(new DataIntegrityViolationException(" update quarter failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in updateQuarter");
        when(rewardsProperties.getQuarterSaveFailed()).thenReturn("Failed to save Quarter");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.updateQuarter(quarterId, mockQuarterDTO));

        //then
        assertEquals("Failed to save Quarter", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete quarter by ID")
    public void testDeleteQuarterById() {

        //given
        Long quarterId = QUARTER_ID_1;
        Quarter existingQuarter = createQuarter(quarterId);
        when(quarterRepository.findById(quarterId)).thenReturn(Optional.of(existingQuarter));
        when(quarterRepository.save(Mockito.any(Quarter.class))).thenReturn(existingQuarter);

        //when and then
        assertDoesNotThrow(() -> quarterService.deleteQuarterById(quarterId));
    }

    @Test
    @DisplayName("Test delete non-existent quarter by ID")
    public void testDeleteQuarterNotFoundById() {

        //given
        Long quarterId = QUARTER_ID_88;
        when(quarterRepository.findById(quarterId)).thenReturn(Optional.empty());
        when(rewardsProperties.getQuartersNotAvailable()).thenReturn("Quarter details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.deleteQuarterById(quarterId));

        //then
        assertEquals("Quarter details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete quarter Exception by ID")
    public void testDeleteQuarterByIdDataIntegrityViolationException() {

        //given
        Long quarterId = QUARTER_ID_1;
        Quarter quarter = createQuarter(quarterId);
        when(quarterRepository.findById(quarterId)).thenReturn(Optional.of(quarter));
        when(quarterRepository.save(quarter)).thenThrow(new DataIntegrityViolationException("quarter save failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in deleteQuarterById");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.deleteQuarterById(quarterId));

        //then
        assertEquals("quarter save failed", exception.getMessage());
    }


    @Test
    @DisplayName("Test fetch active quarter when active quarter exists")
    public void testFetchActiveQuarterDetails() {

        //given
        Quarter activeQuarter = createQuarter(QUARTER_ID_1);
        when(quarterRepository.findByIsActive(true)).thenReturn(activeQuarter);

        //when
        QuarterDTO result = quarterService.fetchActiveQuarter();

        //then
        assertEquals("Q2", result.getName());
        assertEquals("arjun", result.getCreatedBy());
        assertEquals("arjun", result.getUpdatedBy());
        assertEquals("2023", result.getYear());
    }

    @Test
    @DisplayName("Test fetch active quarter when no active quarter exists")
    public void testFetchActiveQuarterDetailsResourceNotFoundException() {

        //given
        when(quarterRepository.findByIsActive(true)).thenReturn(null);
        when(rewardsProperties.getQuarterNotActive()).thenReturn("No active quarter is available");

        //when
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> quarterService.fetchActiveQuarter());

        //then
        assertEquals("No active quarter is available", exception.getMessage());
    }

    @Test
    @DisplayName("Test fetch active quarter when Exception scenario")
    public void testFetchActiveQuarterDataIntegrityViolationException() {

        //given
        when(quarterRepository.findByIsActive(true)).thenThrow(new DataIntegrityViolationException("No active quarter is available"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in fetchActiveQuarter");
        when(rewardsProperties.getQuarterNotActive()).thenReturn("No active quarter is available");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> quarterService.fetchActiveQuarter());

        //then
        assertEquals("No active quarter is available", exception.getMessage());
    }

}