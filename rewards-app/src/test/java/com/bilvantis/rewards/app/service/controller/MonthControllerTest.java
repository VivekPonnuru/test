package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.MonthService;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.app.service.util.RewardAppConstant;
import com.bilvantis.rewards.app.service.util.UserRequestResponseBuilder;
import com.bilvantis.rewards.data.model.MonthDTO;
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

import static com.bilvantis.rewards.app.service.util.MonthControllerTestSupport.createMonthDTO;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.MONTH_ID_1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Month Controller Tests")
public class MonthControllerTest {

    @InjectMocks
    private MonthController monthController;

    @Mock
    private MonthService<MonthDTO, Long> monthService;

    @Test
    @DisplayName("Test create month")
    public void testCreateMonth(){

        //given
        MonthDTO monthDTO = createMonthDTO(MONTH_ID_1);
        when(monthService.createMonth(monthDTO)).thenReturn(monthDTO);

        //when
        ResponseEntity<MonthDTO> response = monthController.createMonth(monthDTO);
        MonthDTO createdMonth = response.getBody();

        //then
        assertMonth(createdMonth);
    }
    @Test
    @DisplayName("Test get all months")
    public void testGetAllMonths() {

        //given
        MonthDTO monthDTO = createMonthDTO(MONTH_ID_1);
        when(monthService.getAllMonths()).thenReturn(Collections.singletonList(monthDTO));
        ResponseEntity<UserResponseDTO> expectedResponse = new ResponseEntity<>(UserRequestResponseBuilder.buildResponseDTO(
                Collections.singletonList(monthDTO), RewardAppConstant.SUCCESS, null), HttpStatus.OK);
        List<QuarterDTO> expectedQuarterList = (List<QuarterDTO>) expectedResponse.getBody().getBody();

        //when
        ResponseEntity<UserResponseDTO> response = monthController.getAllMonths();
        List<MonthDTO> actualMonthList = (List<MonthDTO>) response.getBody().getBody();

        //then
        assertEquals(1, actualMonthList.size());
        assertEquals(1L, actualMonthList.get(0).getId());
        assertEquals("Oct", actualMonthList.get(0).getName());
        assertEquals("pooja", actualMonthList.get(0).getCreatedBy());
        assertEquals("pooja", actualMonthList.get(0).getUpdatedBy());
        assertTrue(actualMonthList.get(0).getIsActive());
    }

    @Test
    @DisplayName("Test update month")
    public void testUpdateMonth() {

        //given
        MonthDTO monthDTO = createMonthDTO(MONTH_ID_1);
        when(monthService.updateMonth(monthDTO)).thenReturn(monthDTO);

        //when
        ResponseEntity<UserResponseDTO> response = monthController.updateMonth(monthDTO);
        MonthDTO activeMonth = (MonthDTO) response.getBody().getBody();

        //then
        assertMonth(activeMonth);
    }
    @Test
    @DisplayName("Test get active month")
    public void testGetActiveMonth(){

        //given
        MonthDTO monthDTO = createMonthDTO(MONTH_ID_1);
        when(monthService.fetchActiveMonth()).thenReturn(monthDTO);

        //when
        ResponseEntity<UserResponseDTO> response = monthController.getActiveMonth();
        MonthDTO activeMonth = (MonthDTO) response.getBody().getBody();

        //then
        assertMonth(activeMonth);
    }
    private static void assertMonth(MonthDTO monthDTO){
        assertEquals(1L, monthDTO.getId());
        assertEquals("Oct", monthDTO.getName());
        assertEquals("pooja", monthDTO.getCreatedBy());
        assertEquals("pooja", monthDTO.getUpdatedBy());
        assertTrue(monthDTO.getIsActive());
    }
}
