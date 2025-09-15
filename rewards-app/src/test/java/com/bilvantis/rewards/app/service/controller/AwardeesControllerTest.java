package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.AwardeesService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.data.model.AwardeesDTO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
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

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.bilvantis.rewards.app.service.util.AwardeesControllerTestSupport.createAwardeesDTOForControllerTest;
import static com.bilvantis.rewards.app.service.util.AwardeesControllerTestSupport.updateAwardeesDTOForControllerTest;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Awardees Controller Tests")
public class AwardeesControllerTest {
    @InjectMocks
    private AwardeesController awardeesController;
    @Mock
    private AwardeesService<AwardeesDTO, Long> awardeesService;

    @Mock
    private ServletOutputStream servletOutputStream;

    @Mock
    private HttpServletResponse httpServletResponse;

    @Test
    @DisplayName("Test create Awardees")
    public void testCreateAwardees() {

        //given
        Long id = ID;
        AwardeesDTO awardeesDTO = createAwardeesDTOForControllerTest(id);
        List<AwardeesDTO> awardeesDTOList = new ArrayList<>();
        awardeesDTOList.add(awardeesDTO);
        when(awardeesService.createAwardee(anyList())).thenReturn(awardeesDTOList);

        ///when
        ResponseEntity<List<AwardeesDTO>> response = awardeesController.createAwardee(awardeesDTOList);
        List<AwardeesDTO> actualAwardee = response.getBody();

        //then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertAwardeesListDTO(actualAwardee);
    }
    @Test
    @DisplayName("Test create Awardees with team name")
    public void testCreateAwardeesTeamName() {

        //given
        AwardeesDTO awardeesDTO = createAwardeesDTOForControllerTest(ID);
        when(awardeesService.createAwardeeWithTeamName(any())).thenReturn(awardeesDTO);

        //when
        ResponseEntity<AwardeesDTO> response = awardeesController.createAwardeeWithTeamName(awardeesDTO);
        AwardeesDTO actualAwardee = response.getBody();

        //then
        assertEquals(1L, actualAwardee.getId());
        assertEquals(1L, actualAwardee.getQuarter().getId());
        assertEquals(1L, actualAwardee.getEmployee().getId());
        assertEquals(1L, actualAwardee.getAward().getId());
        assertEquals("admin", actualAwardee.getCreatedBy());
        assertEquals("admin", actualAwardee.getUpdatedBy());
    }
    @Test
    @DisplayName("Test update Awardee")
    public void testUpdateAwardee() {

        // given
        Long id = ID;
        AwardeesDTO awardeesDTO = updateAwardeesDTOForControllerTest(id);
        when(awardeesService.updateAwardee(anyLong(), any(AwardeesDTO.class))).thenReturn(awardeesDTO);

        // when
        ResponseEntity<UserResponseDTO> response = awardeesController.updateAwardee(id, awardeesDTO);
        AwardeesDTO actualAwardee = (AwardeesDTO) response.getBody().getBody();

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, actualAwardee.getId());
        assertEquals(1L, actualAwardee.getAward().getId());
        assertEquals(1L, actualAwardee.getEmployee().getId());
        assertEquals("JayaSree", actualAwardee.getEmployee().getFirstName());
        assertEquals("654321", actualAwardee.getEmployee().getEmployeeId());
        assertEquals(1L, actualAwardee.getQuarter().getId());
        assertTrue(true);
        assertEquals("admin", actualAwardee.getCreatedBy());
        assertEquals("admin", actualAwardee.getUpdatedBy());
    }

    @Test
    @DisplayName("Test delete Awardee by ID")
    public void testDeleteAwardeeById() {

        //given
        Long id = ID;
        assertDoesNotThrow(() -> awardeesController.deleteAwardeeById(id));

        //when and then
        verify(awardeesService, times(1)).deleteAwardees(id);
    }

    @Test
    @DisplayName("Test get All Awardees")
    public void testGetAllAwardees() {

        // given
        Integer pageNumber = ONE;
        Integer size = TWO;
        String employeeId = EMPLOYEE_ID;
        Long awardId = ID;
        Long quarterId = ID_2;
        AwardeesDTO awardeesDTO = createAwardeesDTOForControllerTest(ID);
        List<AwardeesDTO> awardeesDTOList = Collections.singletonList(awardeesDTO);
        PageRequest pageRequest = PageRequest.of(pageNumber, size);
        Page<AwardeesDTO> awardeesPage = new PageImpl<>(awardeesDTOList, pageRequest, size);
        when(awardeesService.getAllAwardees(pageNumber, size, employeeId, awardId, quarterId,ID)).thenReturn(awardeesPage);

        // when
        ResponseEntity<RewardsResponseDTO> response = awardeesController.getAllAwardees(pageNumber, size, employeeId, awardId, quarterId,ID);
        List<AwardeesDTO> actualAwardee = (List<AwardeesDTO>) response.getBody().getBody();

        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertAwardeesListDTO(actualAwardee);
    }

    @Test
    @DisplayName("Test export Awardees")
    public void testExportAwardees() throws IOException {

        // given
        Long awardId = ID;
        Long quarterId = ID_2;
        when(httpServletResponse.getOutputStream()).thenReturn(servletOutputStream);
        AwardeesDTO awardeesDTO = createAwardeesDTOForControllerTest(ID);
        when(awardeesService.fetchAwardeesFromDatabase(awardId, quarterId, 1)).thenReturn(Collections.singletonList(awardeesDTO));

        // when
        ResponseEntity<UserResponseDTO> actualResponse = awardeesController.fetchAwardeesFromDatabase(httpServletResponse, awardId, quarterId, 1);
        List<AwardeesDTO> actualAwardee = (List<AwardeesDTO>) actualResponse.getBody().getBody();

        // then
        assertEquals(HttpStatus.OK, actualResponse.getStatusCode());
        assertAwardeesListDTO(actualAwardee);
    }

    @Test
    @DisplayName("Test get Awardee by ID")
    public void testGetAwardeeById() {

        // given
        Long id = ID;
        AwardeesDTO awardeesDTO = createAwardeesDTOForControllerTest(ID);
        when(awardeesService.getAwardeeById(anyLong())).thenReturn(awardeesDTO);

        // when
        ResponseEntity<UserResponseDTO> response = awardeesController.getAwardeeById(id);
        AwardeesDTO actualAwardee = (AwardeesDTO) response.getBody().getBody();

        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertAwardeesListDTO(actualAwardee);
    }

    private void assertAwardeesListDTO(AwardeesDTO actualAwardee) {
        assertEquals(1L, actualAwardee.getId());
        assertEquals(1L, actualAwardee.getAward().getId());
        assertEquals(1L, actualAwardee.getEmployee().getId());
        assertEquals(1L, actualAwardee.getQuarter().getId());
        assertTrue(true);
        assertEquals("admin", actualAwardee.getCreatedBy());
        assertEquals("admin", actualAwardee.getUpdatedBy());
    }

    private void assertAwardeesListDTO(List<AwardeesDTO> actualAwardee) {
        assertEquals(1L, actualAwardee.get(0).getId());
        assertEquals(1L, actualAwardee.get(0).getAward().getId());
        assertEquals(1L, actualAwardee.get(0).getEmployee().getId());
        assertEquals(1L, actualAwardee.get(0).getQuarter().getId());
        assertTrue(true);
        assertEquals("admin", actualAwardee.get(0).getCreatedBy());
        assertEquals("admin", actualAwardee.get(0).getUpdatedBy());
    }
}

