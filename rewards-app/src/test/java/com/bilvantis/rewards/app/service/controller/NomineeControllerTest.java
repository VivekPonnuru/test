package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.NomineeService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.app.service.model.UserResponseDTO;
import com.bilvantis.rewards.data.model.NomineeDTO;
import com.bilvantis.rewards.data.model.NomineeResponseDTO;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static com.bilvantis.rewards.app.service.util.NomineeControllerTestSupport.createNomineeDTO;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.ID;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.QUARTER_ID_1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Nominee Controller Tests")
public class NomineeControllerTest {
    @InjectMocks
    private NomineeController nomineeController;
    @Mock
    private NomineeService<NomineeDTO, Long> nomineeService;
    @Mock
    private ServletOutputStream servletOutputStream;
    @Mock
    private HttpServletResponse httpServletResponse;
    @Test
    @DisplayName("test Get All Nominations By Award And Quarter And Nominee")
    public void testGetAllNominationsByAwardAndQuarterAndNominee(){

        //given
        NomineeDTO nomineeDTO = createNomineeDTO(ID);
        when(nomineeService.getAllNomineesForTheAwardAndQuarterAndNomineeAndMonth(ID, QUARTER_ID_1, ID, ID))
                .thenReturn(Collections.singletonList(nomineeDTO));

        //when
        ResponseEntity<RewardsResponseDTO> actualResponse = nomineeController.getAllNominationsByAwardAndQuarterAndNominee(ID, QUARTER_ID_1, ID, ID);
        List<NomineeDTO> actualNomineeList = (List<NomineeDTO>) actualResponse.getBody().getBody();

        //then
        assertEquals(1,actualNomineeList.size());
        assertNominee(actualNomineeList);
    }

    @Test
    @DisplayName("test Create Nominee by Excel")
    public void testGetNomineesWithExcel() throws IOException {

        //given
        NomineeDTO nomineeDTO = createNomineeDTO(ID);
        when(httpServletResponse.getOutputStream()).thenReturn(servletOutputStream);
        when(nomineeService.getAllNomineesForTheAwardAndQuarterAndNomineeAndMonth(ID, ID, null, null))
                .thenReturn(Collections.singletonList(nomineeDTO));

        //when
        ResponseEntity<UserResponseDTO> response = nomineeController.fetchNomineesFromDatabase(httpServletResponse, ID, ID,null);
        List<NomineeDTO> actualNominee = (List<NomineeDTO>) response.getBody().getBody();

        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNominee(actualNominee);

    }
    @Test
    @DisplayName("test Create Nominee")
    public void testCreateNominee() {

        //given
        NomineeDTO nomineeDTO = createNomineeDTO(ID);
        when(nomineeService.createNominee(nomineeDTO)).thenReturn(nomineeDTO);

        //when
        ResponseEntity<NomineeDTO> response = nomineeController.createNominee(nomineeDTO);

        //then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1L, Objects.requireNonNull(response.getBody()).getId());
        assertEquals(1L, Objects.requireNonNull(response.getBody().getNomineeEmployee().getId()));
        assertEquals(1L, Objects.requireNonNull(response.getBody().getNominatedByEmployee().getId()));
        assertEquals(1L, Objects.requireNonNull(response.getBody().getAward().getId()));
        assertEquals(1L, Objects.requireNonNull(response.getBody().getQuarter().getId()));
        assertEquals("test", Objects.requireNonNull(response.getBody().getComments()));
        assertEquals(2f, Objects.requireNonNull(response.getBody().getAverageRating()));
        assertEquals("Pooja", Objects.requireNonNull(response.getBody().getUpdatedBy()));
        assertEquals("Pooja", Objects.requireNonNull(response.getBody().getCreatedBy()));
        assertTrue(Objects.requireNonNull(response.getBody().getIsActive()));
    }
    private static void assertNominee(List<NomineeDTO> nomineeDTOList){
        assertEquals(1L, nomineeDTOList.get(0).getId());
        assertEquals(1L, nomineeDTOList.get(0).getNomineeEmployee().getId());
        assertEquals(1L, nomineeDTOList.get(0).getNominatedByEmployee().getId());
        assertEquals(1L, nomineeDTOList.get(0).getAward().getId());
        assertEquals(1L, nomineeDTOList.get(0).getQuarter().getId());
        assertEquals(2f, nomineeDTOList.get(0).getAverageRating());
        assertEquals("test", nomineeDTOList.get(0).getComments());
        assertEquals("Pooja", nomineeDTOList.get(0).getUpdatedBy());
        assertEquals("Pooja", nomineeDTOList.get(0).getCreatedBy());
        assertTrue(nomineeDTOList.get(0).getIsActive());
    }
}
