package com.bilvantis.rewards.app.service.controller;


import com.bilvantis.rewards.api.service.AwardEmployeeTypesService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static com.bilvantis.rewards.app.service.util.AwardEmployeeTypeControllerTestSupport.createAwardEmployeeTypeDTOForControllerTest;
import static com.bilvantis.rewards.app.service.util.AwardEmployeeTypeControllerTestSupport.updateAwardEmployeeTypeDTOForControllerTest;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Award Employee Type Controller Tests")
public class AwardEmployeeTypeControllerTest {
    @InjectMocks
    private AwardEmployeeTypesController awardEmployeeTypeController;
    @Mock
    private AwardEmployeeTypesService<AwardEmployeeTypesDTO, Long> awardEmployeeTypeService;


    @Test
    @DisplayName("Test get All Award Employee Types")
    public void testGetAllAwardEmployeeTypes() {

        // given
        Integer pageNumber = ONE;
        Integer size = TWO;
        Long eligibleEmployeeType = ID;
        Long nomineeEmployeeType = ID_2;
        Long awardId = ID_3;
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = createAwardEmployeeTypeDTOForControllerTest(ID_2);
        List<AwardEmployeeTypesDTO> awardeesEmployeeTypesDTOList = Collections.singletonList(awardEmployeeTypesDTO);
        PageRequest pageRequest = PageRequest.of(pageNumber, size);
        Page<AwardEmployeeTypesDTO> awardeesPage = new PageImpl<>(awardeesEmployeeTypesDTOList, pageRequest, size);
        when(awardEmployeeTypeService.getAllAwardEmployeeTypes(pageNumber, size, eligibleEmployeeType, nomineeEmployeeType, awardId)).thenReturn(awardeesPage);

        // when
        ResponseEntity<RewardsResponseDTO> response = awardEmployeeTypeController.getAllAwardEmployeeTypes(pageNumber, size, eligibleEmployeeType, nomineeEmployeeType, awardId);
        List<AwardEmployeeTypesDTO> actualAwardEmployeeListTypes = (List<AwardEmployeeTypesDTO>) response.getBody().getBody();

        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertAwardEmployeeTypesListDTO(actualAwardEmployeeListTypes);
    }

    @Test
    @DisplayName("Test get Award Employee Types")
    public void testGetAwardEmployeeTypes() {

        // given
        Long id = ID;
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = createAwardEmployeeTypeDTOForControllerTest(ID_2);
        when(awardEmployeeTypeService.getAwardEmployeeTypesById(anyLong())).thenReturn(awardEmployeeTypesDTO);

        // when
        ResponseEntity<RewardsResponseDTO> response = awardEmployeeTypeController.getAwardEmployeeTypes(id);
        AwardEmployeeTypesDTO actualAwardEmployeeTypes = (AwardEmployeeTypesDTO) response.getBody().getBody();

        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertAwardEmployeeTypesListDTO(List.of(actualAwardEmployeeTypes));
    }

    @Test
    @DisplayName("Test create Award Employee Types")
    public void testCreateAwardEmployeeTypes() {

        // given
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = createAwardEmployeeTypeDTOForControllerTest(ID_2);
        when(awardEmployeeTypeService.createAwardEmployeeTypes(awardEmployeeTypesDTO)).thenReturn(awardEmployeeTypesDTO);

        //when
        ResponseEntity<AwardEmployeeTypesDTO> response = awardEmployeeTypeController.createAwardEmployeeTypes(awardEmployeeTypesDTO);

        //then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        AwardEmployeeTypesDTO actualAwardEmployeeTypes = (AwardEmployeeTypesDTO) response.getBody();
        assertAwardEmployeeTypesListDTO(List.of(actualAwardEmployeeTypes));
    }

    @Test
    @DisplayName("Test update Award Employee Types")
    public void testUpdateAwardEmployeeTypes() {

        // given
        Long id = ID;
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = updateAwardEmployeeTypeDTOForControllerTest(ID_2);
        when(awardEmployeeTypeService.updateAwardEmployeeTypesById(anyLong(), any(AwardEmployeeTypesDTO.class))).thenReturn(awardEmployeeTypesDTO);

        // when
        ResponseEntity<RewardsResponseDTO> response = awardEmployeeTypeController.updateAwardEmployeeTypes(id, awardEmployeeTypesDTO);
        AwardEmployeeTypesDTO actualAwardEmployeeTypes = (AwardEmployeeTypesDTO) response.getBody().getBody();

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2L, actualAwardEmployeeTypes.getId());
        assertEquals(2L, actualAwardEmployeeTypes.getEligibleEmployeeType().getId());
        assertEquals("Developer", actualAwardEmployeeTypes.getEligibleEmployeeType().getDesignation());
        assertEquals(1L, actualAwardEmployeeTypes.getNomineeEmployeeType().getId());
        assertEquals(2L, actualAwardEmployeeTypes.getAward().getId());
        assertEquals("admin", actualAwardEmployeeTypes.getCreatedBy());
        assertEquals("admin", actualAwardEmployeeTypes.getUpdatedBy());
    }

    @Test
    @DisplayName("Test delete Award Employee Types")
    public void testDeleteAwardEmployeeTypes() {

        //given
        Long id = ID;
        assertDoesNotThrow(() -> awardEmployeeTypeController.deleteAwardEmployeeTypes(ID));

        //when and then
        verify(awardEmployeeTypeService, times(1)).deleteAwardEmployeeTypesById(id);
    }

    private void assertAwardEmployeeTypesListDTO(List<AwardEmployeeTypesDTO> actualAwardEmployeeListTypes) {
        assertEquals(1, actualAwardEmployeeListTypes.size());
        assertEquals(2L, actualAwardEmployeeListTypes.get(0).getId());
        assertEquals(2L, actualAwardEmployeeListTypes.get(0).getEligibleEmployeeType().getId());
        assertEquals(1L, actualAwardEmployeeListTypes.get(0).getNomineeEmployeeType().getId());
        assertEquals(2L, actualAwardEmployeeListTypes.get(0).getAward().getId());
        assertTrue(true);
        assertEquals("admin", actualAwardEmployeeListTypes.get(0).getCreatedBy());
        assertEquals("admin", actualAwardEmployeeListTypes.get(0).getUpdatedBy());
    }
}
