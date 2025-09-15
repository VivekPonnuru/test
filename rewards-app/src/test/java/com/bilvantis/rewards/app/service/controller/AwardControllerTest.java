package com.bilvantis.rewards.app.service.controller;

import com.bilvantis.rewards.api.service.AwardService;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import com.bilvantis.rewards.data.model.AwardDTO;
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

import java.util.ArrayList;
import java.util.List;

import static com.bilvantis.rewards.app.service.util.AwardControllerTestSupport.createAwardDTO;
import static com.bilvantis.rewards.app.service.util.AwardControllerTestSupport.updateAwardDTO;
import static com.bilvantis.rewards.app.service.util.RewardAppTestConstant.*;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Award Controller Tests")
public class AwardControllerTest {
    @InjectMocks
    private AwardController awardController;
    @Mock
    private AwardService<AwardDTO, Long> awardService;

    @Test
    @DisplayName("Test create Awardees")
    public void testCreateAwardees() {

        // given
        AwardDTO awardDTO = createAwardDTO(ID);
        when(awardService.createAward(awardDTO)).thenReturn(awardDTO);

        ///when
        ResponseEntity<AwardDTO> response = awardController.createAward(awardDTO);

        //then
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        AwardDTO actualAward = (AwardDTO) response.getBody();
        assertAwardListDTO(List.of(actualAward));
    }

    @Test
    @DisplayName("Test update Award")
    public void testUpdateAward() {

        // given
        Long id = ID;
        AwardDTO awardDTO = updateAwardDTO(id);
        when(awardService.updateAwardById(anyLong(), any(AwardDTO.class))).thenReturn(awardDTO);

        // when
        ResponseEntity<RewardsResponseDTO> response = awardController.updateAward(id, awardDTO);
        AwardDTO actualAward = (AwardDTO) response.getBody().getBody();

        // then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, actualAward.getId());
        assertEquals("For every minute spent organizing, an hour is earned.", actualAward.getName());
        assertEquals("In special recognition of your superior dedication and performance this year.", actualAward.getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.",
                actualAward.getCriteria());
        assertEquals(1L, actualAward.getFrequency().getId());
    }

    @Test
    @DisplayName("Test delete Award")
    public void testDeleteAward() {

        //when
        assertDoesNotThrow(() -> awardController.deleteAward(ID));

        //then
        verify(awardService, times(1)).deleteAwardById(ID);
    }

    @Test
    @DisplayName("Test get All Awards")
    public void testGetAllAwards() {

        //given
        Integer pageNumber = ONE;
        Integer size = TWO;
        AwardDTO awardDTO = createAwardDTO(ID);
        List<AwardDTO> awardDTOList = new ArrayList<>();
        awardDTOList.add(awardDTO);
        PageRequest pageRequest = PageRequest.of(pageNumber, size);
        Page<AwardDTO> awardDTOS = new PageImpl<>(awardDTOList, pageRequest, size);
        when(awardService.getAllAwards(pageNumber, size)).thenReturn(awardDTOS);

        //when
        ResponseEntity<RewardsResponseDTO> response = awardController.getAllAwards(pageNumber, size);
        List<AwardDTO> actualAwardList = (List<AwardDTO>) response.getBody().getBody();

        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertAwardListDTO(actualAwardList);
    }

    @Test
    @DisplayName("Test get Award by ID")
    public void testGetAwardById() {

        // given
        Long id = ID;
        AwardDTO awardDTO = createAwardDTO(ID);
        when(awardService.getAwardById(anyLong())).thenReturn(awardDTO);

        // when
        ResponseEntity<RewardsResponseDTO> response = awardController.getAwardById(id);
        AwardDTO actualAward = (AwardDTO) response.getBody().getBody();

        //then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertAwardListDTO(List.of(actualAward));
    }

    private void assertAwardListDTO(List<AwardDTO> actualAwardList) {
        assertEquals(1, actualAwardList.size());
        assertEquals(1L, actualAwardList.get(0).getId());
        assertEquals("Best Organization Support - The Atlas", actualAwardList.get(0).getName());
        assertEquals("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.", actualAwardList.get(0).getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.", actualAwardList.get(0).getCriteria());
        assertEquals(1L, actualAwardList.get(0).getFrequency().getId());
    }

}

