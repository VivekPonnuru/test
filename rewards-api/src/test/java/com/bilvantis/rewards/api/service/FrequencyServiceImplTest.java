package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.impl.FrequencyServiceImpl;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Frequency;
import com.bilvantis.rewards.dao.data.repository.FrequencyRepository;
import com.bilvantis.rewards.data.model.FrequencyDTO;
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

import static com.bilvantis.rewards.api.util.FrequencySupport.convertFrequencyDTOToFrequencyEntity;
import static com.bilvantis.rewards.api.util.FrequencyTestSupport.createFrequency;
import static com.bilvantis.rewards.api.util.FrequencyTestSupport.createFrequencyDTO;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Frequency service Tests")
public class FrequencyServiceImplTest {

    @InjectMocks
    private FrequencyServiceImpl frequencyService;

    @Mock
    private FrequencyRepository frequencyRepository;

    @Mock
    private RewardsProperties rewardsProperties;

    @Test
    @DisplayName("Test to get all frequencies")
    public void testGetAllFrequencies() {

        // given
        Frequency frequency = createFrequency(FREQUENCY_ID_1);
        List<Frequency> mockFrequencies = Collections.singletonList(frequency);
        when(frequencyRepository.findAll()).thenReturn(mockFrequencies);

        // when
        List<FrequencyDTO> frequencyDTOList = frequencyService.getAllFrequencies();

        //then
        assertEquals(1,frequencyDTOList.size());
        assertEquals(1L,frequencyDTOList.get(0).getId());
        assertEquals("Quarterly",frequencyDTOList.get(0).getName());
        assertEquals("SYSTEM",frequencyDTOList.get(0).getCreatedBy());
        assertEquals("SYSTEM",frequencyDTOList.get(0).getUpdatedBy());
        assertTrue(frequencyDTOList.get(0).getIsActive());
    }

    @Test
    @DisplayName("Test to get all frequencies with Empty result")
    public void testGetEmptyFrequencies() {

        // given
        when(frequencyRepository.findAll()).thenReturn(Collections.emptyList());
        when(rewardsProperties.getFrequenciesNotAvailable()).thenReturn("Frequency details not present in the system");

        // when
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> frequencyService.getAllFrequencies());

        //then
        assertEquals("Frequency details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all Frequencies DataIntegrityViolation Exception")
    public void testGetAllFrequenciesDataIntegrityViolationException() {

        //given
        when(frequencyRepository.findAll()).thenThrow(new DataIntegrityViolationException("Frequency details not present in the system"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in getAllFrequencies");
        when(rewardsProperties.getFrequenciesNotAvailable()).thenReturn("Frequency details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.getAllFrequencies());

        //then
        assertEquals("Frequency details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test to get frequency by ID")
    public void testGetFrequencyById() {

        //given
        Frequency frequency = createFrequency(FREQUENCY_ID_1);
        when(frequencyRepository.findById(FREQUENCY_ID_1)).thenReturn(Optional.of(frequency));

        //when
        FrequencyDTO frequencyDTO = frequencyService.getFrequencyById(FREQUENCY_ID_1);

        //then
        assertEquals("Quarterly", frequencyDTO.getName());
        assertEquals("SYSTEM",frequencyDTO.getUpdatedBy());
        assertEquals("SYSTEM",frequencyDTO.getUpdatedBy());
        assertTrue(frequencyDTO.getIsActive());
        assertEquals(1L,frequencyDTO.getId());
    }

    @Test
    @DisplayName("Test get frequency by ID  with NULL")
    public void testGetFrequencyByIdNull() {

        //given
        when(rewardsProperties.getFrequencyIdNotNull()).thenReturn("Frequency id should not be null or empty");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.getFrequencyById(null));

        //then
        assertEquals("Frequency id should not be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Test get frequency not available for id")
    public void testGetFrequencyNotAvailableForId() {

        //given
        Long frequencyId=FREQUENCY_ID_60;
        when(rewardsProperties.getFrequencyNotAvailableForId()).thenReturn("Frequency is not available for given id: 60");

        //when
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> frequencyService.getFrequencyById(frequencyId));

        //then
        assertEquals("Frequency is not available for given id: 60", exception.getMessage());
    }

    @Test
    @DisplayName("Test get frequency DataIntegrityViolation Exception")
    public void testGetFrequencyByIdDataIntegrityViolationException() {

        //given
        when(frequencyRepository.findById(FREQUENCY_ID_90)).thenThrow(new DataIntegrityViolationException("Frequency details not present in the system"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in getFrequencyById");
        when(rewardsProperties.getFrequenciesNotAvailable()).thenReturn("Frequency details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.getFrequencyById(FREQUENCY_ID_90));

        //then
        assertEquals("Frequency details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test create frequency already available")
    public void testCreateFrequencyAlreadyAvailable() {

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(FREQUENCY_ID_1);
        Frequency frequency = createFrequency(FREQUENCY_ID_1);
        when(frequencyRepository.findByName(frequencyDTO.getName())).thenReturn(frequency);
        when(rewardsProperties.getFrequencyAlreadyAvailable()).thenReturn("Frequency with name test is already available");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.createFrequency(frequencyDTO));

        //then
        assertEquals("Frequency with name test is already available", exception.getMessage());
    }

    @Test
    @DisplayName("Test to create frequency")
    public void testCreateFrequency() {

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(FREQUENCY_ID_1);
        Frequency frequency = convertFrequencyDTOToFrequencyEntity((frequencyDTO));
        when(frequencyRepository.save(frequency)).thenReturn(frequency);

        //when
        FrequencyDTO savedFrequency = frequencyService.createFrequency(frequencyDTO);

        //then
        assertEquals(1L,savedFrequency.getId());
        assertEquals("SYSTEM",savedFrequency.getCreatedBy());
        assertEquals("SYSTEM",savedFrequency.getUpdatedBy());
        assertTrue(savedFrequency.getIsActive());
        assertEquals("Quarterly", savedFrequency.getName());
    }

    @Test
    @DisplayName("Test create frequency DataIntegrityViolation Exception")
    public void testCreateFrequencyDataIntegrityViolationException() {

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(FREQUENCY_ID_1);
        Frequency frequency = createFrequency(FREQUENCY_ID_1);
        when(frequencyRepository.findByName(frequency.getName())).thenThrow(new DataIntegrityViolationException("Frequency details not present in the system"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in createFrequency");
        when(rewardsProperties.getFrequencySaveFailed()).thenReturn("Failed to save frequency");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.createFrequency(frequencyDTO));

        //then
        assertEquals("Failed to save frequency", exception.getMessage());
    }

    @Test
    @DisplayName("Test to update frequency")
    public void testUpdateFrequency() {

        //given
        FrequencyDTO frequencyDTO =createFrequencyDTO(FREQUENCY_ID_1);
        Frequency frequency = createFrequency(FREQUENCY_ID_1);
        when(frequencyRepository.findById(FREQUENCY_ID_1)).thenReturn(Optional.of(frequency));
        when(frequencyRepository.save(convertFrequencyDTOToFrequencyEntity(frequencyDTO))).thenReturn(frequency);

        //when
        FrequencyDTO updatedFrequencyDTO = frequencyService.updateFrequency(FREQUENCY_ID_1, frequencyDTO);

        //then
        assertEquals(1L,updatedFrequencyDTO.getId());
        assertEquals("Quarterly",updatedFrequencyDTO.getName());
        assertEquals("SYSTEM",updatedFrequencyDTO.getCreatedBy());
        assertEquals("SYSTEM",updatedFrequencyDTO.getUpdatedBy());
        assertTrue(updatedFrequencyDTO.getIsActive());
    }

    @Test
    @DisplayName("Test update frequency with ID mismatch")
    public void testUpdateFrequencyIdMismatch() {

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(FREQUENCY_ID_60);
        when(rewardsProperties.getFrequencyIdMismatch()).thenReturn("Frequency id given in URL 1 and payload 60 should match");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.updateFrequency(FREQUENCY_ID_1, frequencyDTO));

        //then
        assertEquals("Frequency id given in URL 1 and payload 60 should match", exception.getMessage());
    }

    @Test
    @DisplayName("Test update frequency not available for ID")
    public void testUpdateFrequencyNotAvailableForId() {

        //given
        Long frequencyId = FREQUENCY_ID_60;
        FrequencyDTO frequencyDTO = createFrequencyDTO(frequencyId);
        when(rewardsProperties.getFrequencyNotAvailableForId()).thenReturn("Frequency is not available for given id: 60");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.updateFrequency(frequencyId, frequencyDTO));

        //then
        assertEquals("Frequency is not available for given id: 60", exception.getMessage());
    }

    @Test
    @DisplayName("Test update frequency DataIntegrityViolation Exception")
    public void testUpdateFrequencyDataIntegrityViolationException() {

        //given
        Long frequencyId = FREQUENCY_ID_60;
        FrequencyDTO frequencyDTO = createFrequencyDTO(frequencyId);
        Frequency frequency = createFrequency(frequencyId);
        when(frequencyRepository.findById(frequencyId)).thenReturn(Optional.of(frequency));
        when(frequencyRepository.save(convertFrequencyDTOToFrequencyEntity(frequencyDTO))).thenThrow(new DataIntegrityViolationException(" update frequency failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in updateFrequency");
        when(rewardsProperties.getFrequencySaveFailed()).thenReturn("Failed to save Frequency");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> frequencyService.updateFrequency(frequencyId, frequencyDTO));

        //then
        assertEquals("Failed to save Frequency", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete frequency")
    public void testDeleteFrequencyById() {

        //given
        Frequency frequency = createFrequency(FREQUENCY_ID_1);
        when(frequencyRepository.findById(FREQUENCY_ID_1)).thenReturn(Optional.of(frequency));
        when(frequencyRepository.save(Mockito.any(Frequency.class))).thenReturn(frequency);

        //when and then
        assertDoesNotThrow(() -> frequencyService.deleteFrequency(FREQUENCY_ID_1));
    }

    @Test
    @DisplayName("Test delete frequency not available")
    public void testDeleteFrequencyNotAvailable() {

        //given
        when(rewardsProperties.getFrequenciesNotAvailable()).thenReturn("Frequency details not present in the system");

        //when
        ApplicationException applicationException = assertThrows(ApplicationException.class, () -> frequencyService.deleteFrequency(FREQUENCY_ID_1));

        //then
        assertEquals("Frequency details not present in the system", applicationException.getMessage());
    }

    @Test
    @DisplayName("Test delete frequency DataIntegrityViolation Exception")
    public void testDeleteFrequencyDataIntegrityViolationException() {

        //given
        Frequency frequency = createFrequency(FREQUENCY_ID_1);
        when(frequencyRepository.save(frequency)).thenThrow(new DataIntegrityViolationException("delete frequency failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in deleteFrequency");
        when(rewardsProperties.getFrequenciesNotAvailable()).thenReturn("Frequency details not present in the system");
        when(frequencyRepository.findById(FREQUENCY_ID_1)).thenReturn(Optional.of(frequency));

        //when
        ApplicationException applicationException = assertThrows(ApplicationException.class, () -> frequencyService.deleteFrequency(FREQUENCY_ID_1));

        //then
        assertEquals("Frequency details not present in the system", applicationException.getMessage());
    }
}
