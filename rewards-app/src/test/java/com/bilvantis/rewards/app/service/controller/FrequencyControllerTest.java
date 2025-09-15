package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.FrequencyService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.data.model.FrequencyDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.bilvantis.rewards.app.service.util.FrequencyControllerTestSupport.createFrequencyDTO;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.FREQUENCY_ID_1;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.ID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Frequency Controller Tests")
public class FrequencyControllerTest {

    @InjectMocks
    private FrequencyController frequencyController;

    @Mock
    private FrequencyService<FrequencyDTO, Long> frequencyService;

    @Test
    @DisplayName("Test get all frequencies")
    public void testGetAllFrequencies(){

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(ID);
        when(frequencyService.getAllFrequencies()).thenReturn(Collections.singletonList(frequencyDTO));

        //when
        ResponseEntity<UserResponseDTO> response = frequencyController.getAllFrequencies();
        List<FrequencyDTO> actualFrequencyDTO = (List<FrequencyDTO>) Objects.requireNonNull(response.getBody().getBody());

        //then
        assertEquals(1L, actualFrequencyDTO.get(0).getId());
        assertEquals("Quarterly" ,actualFrequencyDTO.get(0).getName());
        assertEquals("SYSTEM", actualFrequencyDTO.get(0).getUpdatedBy());
        assertEquals("SYSTEM", actualFrequencyDTO.get(0).getCreatedBy());
        assertTrue(actualFrequencyDTO.get(0).getIsActive());
    }

    @Test
    @DisplayName("Test get frequency by ID")
    public void testGetFrequencyById() {

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(ID);
        when(frequencyService.getFrequencyById(FREQUENCY_ID_1)).thenReturn(frequencyDTO);

        //when
        ResponseEntity<UserResponseDTO> response = frequencyController.getFrequencyById(FREQUENCY_ID_1);
        FrequencyDTO actualFrequencyDTO = (FrequencyDTO) Objects.requireNonNull(response.getBody().getBody());

        //then
        assertsOfFrequency(actualFrequencyDTO);
    }

    @Test
    @DisplayName("Test create frequency")
    public void testCreateFrequency() {

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(ID);
        when(frequencyService.createFrequency(frequencyDTO)).thenReturn(frequencyDTO);

        ///when
        ResponseEntity<UserResponseDTO> response = frequencyController.createFrequency(frequencyDTO);
        FrequencyDTO actualFrequencyDTO = (FrequencyDTO) Objects.requireNonNull(response.getBody().getBody());

        //then
        assertsOfFrequency(actualFrequencyDTO);
    }

    @Test
    @DisplayName("Test update frequency")
    public void testUpdateFrequency() {

        //given
        FrequencyDTO frequencyDTO = createFrequencyDTO(ID);
        when(frequencyService.updateFrequency(FREQUENCY_ID_1, frequencyDTO)).thenReturn(frequencyDTO);

        //when
        ResponseEntity<UserResponseDTO> response = frequencyController.updateFrequency(FREQUENCY_ID_1, frequencyDTO);
        FrequencyDTO actualFrequencyDTO = (FrequencyDTO) Objects.requireNonNull(response.getBody()).getBody();

        //then
        assertsOfFrequency(actualFrequencyDTO);
    }

    @Test
    @DisplayName("Test delete frequency by ID")
    public void testDeleteFrequencyById() {

        //when
        assertDoesNotThrow(() -> frequencyController.deleteFrequencyById(FREQUENCY_ID_1));

        //then
        verify(frequencyService, times(1)).deleteFrequency(FREQUENCY_ID_1);
    }
    private static void assertsOfFrequency(FrequencyDTO frequencyDTO){
        assertEquals(1L, frequencyDTO.getId());
        assertEquals("Quarterly" , frequencyDTO.getName());
        assertEquals("SYSTEM", frequencyDTO.getUpdatedBy());
        assertEquals("SYSTEM", frequencyDTO.getCreatedBy());
        assertTrue(frequencyDTO.getIsActive());
    }
}
