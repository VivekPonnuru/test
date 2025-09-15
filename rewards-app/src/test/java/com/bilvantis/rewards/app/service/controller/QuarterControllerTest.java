package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.QuarterService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.QuarterDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.bilvantis.rewards.app.service.util.QuarterControllerTestSupport.createQuarterDTO;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.QUARTER_ID_1;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.QUARTER_ID_55;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Quarter Controller Tests")
public class QuarterControllerTest {

    @InjectMocks
    private QuarterController quarterController;

    @Mock
    private QuarterService<QuarterDTO, Long> quarterService;

    @Test
    @DisplayName("Test get all quarters")
    public void testGetAllQuarters() {

        //given
        QuarterDTO quarterDTO = createQuarterDTO(QUARTER_ID_1);

        when(quarterService.getAllQuarters()).thenReturn(Collections.singletonList(quarterDTO));
        ResponseEntity<UserResponseDTO> expectedResponse = new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                Collections.singletonList(quarterDTO), RewardAppConstant.SUCCESS, null), HttpStatus.OK);
        List<QuarterDTO> expectedQuarterList = (List<QuarterDTO>) expectedResponse.getBody().getBody();

        //when
        ResponseEntity<UserResponseDTO> response = quarterController.getAllQuarters();
        List<QuarterDTO> actualQuarterList = (List<QuarterDTO>) response.getBody().getBody();

        //then
        assertEquals(1, actualQuarterList.size());
        assertEquals(expectedQuarterList.get(0).getId(), actualQuarterList.get(0).getId());
        assertEquals(expectedQuarterList.get(0).getName(), actualQuarterList.get(0).getName());
        assertEquals(expectedQuarterList.get(0).getYear(), actualQuarterList.get(0).getYear());
        assertEquals(expectedQuarterList.get(0).getCreatedBy(), actualQuarterList.get(0).getCreatedBy());
        assertEquals(expectedQuarterList.get(0).getUpdatedBy(), actualQuarterList.get(0).getUpdatedBy());
        assertEquals(expectedQuarterList.get(0).getIsActive(), actualQuarterList.get(0).getIsActive());
        assertEquals(expectedResponse.getStatusCode(), response.getStatusCode());
    }

    @Test
    @DisplayName("Test get quarter by ID")
    public void testGetQuarterById() {

        //given
        Long quarterId = QUARTER_ID_1;
        QuarterDTO quarterDTO = createQuarterDTO(QUARTER_ID_1);
        when(quarterService.getQuarterById(quarterId)).thenReturn(quarterDTO);
        ResponseEntity<UserResponseDTO> expectedResponse = new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                quarterDTO, RewardAppConstant.SUCCESS, null), HttpStatus.OK);
        QuarterDTO expectedQuarterDTO = (QuarterDTO) Objects.requireNonNull(expectedResponse.getBody()).getBody();

        //when
        ResponseEntity<UserResponseDTO> response = quarterController.getQuarterById(quarterId);
        QuarterDTO actualQuarterDTO = (QuarterDTO) Objects.requireNonNull(response.getBody()).getBody();

        //then
        assertEquals(expectedQuarterDTO.getId(),actualQuarterDTO.getId());
        assertEquals(expectedQuarterDTO.getName(),actualQuarterDTO.getName());
        assertEquals(expectedQuarterDTO.getYear(),actualQuarterDTO.getYear());
        assertEquals(expectedQuarterDTO.getCreatedBy(),actualQuarterDTO.getCreatedBy());
        assertEquals(expectedQuarterDTO.getUpdatedBy(),actualQuarterDTO.getUpdatedBy());
        assertEquals(expectedQuarterDTO.getIsActive(),actualQuarterDTO.getIsActive());
        assertEquals(expectedResponse.getStatusCode(), response.getStatusCode());
    }

    @Test
    @DisplayName("Test create quarter")
    public void testCreateQuarter() {

        //given
        QuarterDTO quarterDTO = createQuarterDTO(QUARTER_ID_1);
        when(quarterService.createQuarter(quarterDTO)).thenReturn(quarterDTO);

        ///when
        ResponseEntity<QuarterDTO> response = quarterController.createQuarter(quarterDTO);

        //then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(quarterDTO, response.getBody());
        assertEquals(1L, Objects.requireNonNull(response.getBody()).getId());
        assertEquals("Q2", Objects.requireNonNull(response.getBody()).getName());
        assertEquals("2023", Objects.requireNonNull(response.getBody()).getYear());
        assertEquals("arjun", Objects.requireNonNull(response.getBody()).getCreatedBy());
        assertEquals("arjun", Objects.requireNonNull(response.getBody()).getUpdatedBy());
        assertEquals(true, Objects.requireNonNull(response.getBody()).getIsActive());
    }

    @Test
    @DisplayName("Test update quarter")
    public void testUpdateQuarter() {

        //given
        Long quarterId = QUARTER_ID_55;
        QuarterDTO quarterDTO = createQuarterDTO(QUARTER_ID_1);
        when(quarterService.updateQuarter(quarterId, quarterDTO)).thenReturn(quarterDTO);
        ResponseEntity<UserResponseDTO> expectedResponse = new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                quarterDTO, RewardAppConstant.SUCCESS, null), HttpStatus.OK);
        QuarterDTO expectedQuarterDTO = (QuarterDTO) Objects.requireNonNull(expectedResponse.getBody()).getBody();

        //when
        ResponseEntity<UserResponseDTO> response = quarterController.updateQuarter(quarterId, quarterDTO);
        QuarterDTO actualQuarterDTO = (QuarterDTO) Objects.requireNonNull(response.getBody()).getBody();

        //then
        assertEquals(expectedQuarterDTO.getId(),actualQuarterDTO.getId());
        assertEquals(expectedQuarterDTO.getName(),actualQuarterDTO.getName());
        assertEquals(expectedQuarterDTO.getYear(),actualQuarterDTO.getYear());
        assertEquals(expectedQuarterDTO.getCreatedBy(),actualQuarterDTO.getCreatedBy());
        assertEquals(expectedQuarterDTO.getUpdatedBy(),actualQuarterDTO.getUpdatedBy());
        assertEquals(expectedQuarterDTO.getIsActive(),actualQuarterDTO.getIsActive());
        assertEquals(expectedResponse.getStatusCode(), response.getStatusCode());
    }

    @Test
    @DisplayName("Test delete quarter by ID")
    public void testDeleteQuarterById() {

        //when
        Long quarterId = QUARTER_ID_1;
        assertDoesNotThrow(() -> quarterController.deleteQuarterById(quarterId));

        //then
        verify(quarterService, times(1)).deleteQuarterById(quarterId);
    }

}
