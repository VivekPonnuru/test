package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.impl.AwardServiceImpl;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.api.validation.AwardValidation;
import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.dao.data.repository.AwardRepository;
import com.bilvantis.rewards.data.model.AwardDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.bilvantis.rewards.api.util.AwardTestSupport.*;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Award Service Tests")
public class AwardServiceImplTest {

    @InjectMocks
    private AwardServiceImpl awardService;

    @Mock
    private AwardRepository awardRepository;

    @Mock
    private RewardsProperties rewardsProperties;

    @Mock
    private AwardValidation<AwardDTO, Long> awardValidation;

    @Test
    @DisplayName("Test get all awards")
    public void testGetAllAwards() {

        //given
        Integer pageNumber = NUMBER;
        Integer pageSize = NUMBER;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Award award = createAward(ID);
        Award award2 = createAward(ID_2);
        List<Award> awardList = new ArrayList<>();
        awardList.add(award);
        awardList.add(award2);
        Page<Award> awardPage = new PageImpl<>(awardList);
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(pageable);
        when(awardRepository.findAll(rewardsProperties.getPageRequest(pageNumber, pageSize))).thenReturn(awardPage);

        //when
        Page<AwardDTO> awardDTOS = awardService.getAllAwards(pageNumber, pageSize);

        //then
        assertNotNull(awardDTOS);
        assertEquals(2, awardDTOS.getSize());
        assertEquals(1L, awardDTOS.get().toList().get(0).getId());
        assertEquals("Best Organization Support - The Atlas", awardDTOS.get().toList().get(0).getName());
        assertEquals("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation."
                , awardDTOS.get().toList().get(0).getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team."
                , awardDTOS.get().toList().get(0).getCriteria());
        assertEquals(1L, awardDTOS.get().toList().get(0).getFrequency().getId());
        assertTrue(awardDTOS.get().toList().get(0).getIsActive());
        assertEquals("SYSTEM", awardDTOS.get().toList().get(0).getCreatedBy());
        assertEquals("SYSTEM", awardDTOS.get().toList().get(0).getUpdatedBy());

    }

    @Test
    @DisplayName("Test get all awards not available")
    public void testGetAllAwardsNotAvailable() {

        //given
        Integer pageNumber = NUMBER;
        Integer pageSize = NUMBER;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        Page<Award> awardPage = new PageImpl<>(Collections.emptyList());
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(pageable);
        when(awardRepository.findAll(rewardsProperties.getPageRequest(pageNumber, pageSize))).thenReturn(awardPage);
        when(rewardsProperties.getAwardNotAvailable()).thenReturn("Awards are not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.getAllAwards(pageNumber, pageSize));

        //then
        assertNotNull(exception);
        assertEquals("Awards are not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all awards DataIntegrityViolation Exception")
    public void testGetAllAwardsDataIntegrityViolationException() {

        //given
        Integer pageNumber = NUMBER;
        Integer pageSize = NUMBER;
        Pageable pageable = PageRequest.of(pageNumber, pageSize);
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(pageable);
        when(awardRepository.findAll(rewardsProperties.getPageRequest(pageNumber, pageSize))).thenThrow(new DataIntegrityViolationException("Failed save get the awards"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in getAllAwards");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.getAllAwards(pageNumber, pageSize));

        //then
        assertEquals("Failed save get the awards", exception.getMessage());
    }

    @Test
    @DisplayName("Test get award by id")
    public void testGetAwardById() {

        //given
        Long awardId = ID;
        Optional<Award> optionalAward = Optional.of(createAward(awardId));
        when(awardRepository.findById(awardId)).thenReturn(optionalAward);

        //when
        AwardDTO responseAwardDTO = awardService.getAwardById(awardId);

        //then
        assertsAward(responseAwardDTO);
    }

    @Test
    @DisplayName("Test get award by id as empty result")
    public void testGetAwardByIdEmptyResult() {

        //given
        Long awardId = ID;
        when(awardRepository.findById(awardId)).thenReturn(Optional.empty());
        when(rewardsProperties.getAwardNotFound()).thenReturn("Award is not available for given id: 1");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.getAwardById(awardId));

        //then
        assertEquals("Award is not available for given id: 1", exception.getMessage());
    }

    @Test
    @DisplayName("Test get award by id DataIntegrityViolation Exception")
    public void testGetAwardByIdDataIntegrityViolationException() {

        //given
        Long awardId = ID;
        when(awardRepository.findById(awardId)).thenThrow(new DataIntegrityViolationException("Failed to get the award"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in getAwardById");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.getAwardById(awardId));

        //then
        assertEquals("Failed to get the award", exception.getMessage());
    }

    @Test
    @DisplayName("Test create award")
    public void testCreateAward() {

        //given
        Long awardId = ID;
        AwardDTO awardDTO = createAwardDTO(awardId);
        Award award = createAward(awardId);
        doNothing().when(awardValidation).validateAwardByNameAndFrequencyId(awardDTO);
        when(awardRepository.save(any(Award.class))).thenReturn(award);

        //when
        AwardDTO responseAwardDTO = awardService.createAward(awardDTO);

        //then
        assertsAward(responseAwardDTO);
    }

    @Test
    @DisplayName("Test create award DataIntegrityViolation Exception")
    public void testCreateAwardDataIntegrityViolationException() {

        //given
        AwardDTO awardDTO = createAwardDTO(ID);
        doNothing().when(awardValidation).validateAwardByNameAndFrequencyId(awardDTO);
        when(awardRepository.save(any(Award.class))).thenThrow(new DataIntegrityViolationException("Failed to save award"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in createAward");
        when(rewardsProperties.getAwardSaveFailed()).thenReturn("Failed to save Award");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.createAward(awardDTO));

        //then
        assertEquals("Failed to save Award", exception.getMessage());
    }

    @Test
    @DisplayName("Test update award by id")
    public void testUpdateAwardById() {

        //given
        Long awardId = ID;
        AwardDTO awardDTO = createAwardDTO(awardId);
        Award award = createAward(awardId);
        when(awardRepository.findById(awardId)).thenReturn(Optional.of(award));
        when(awardRepository.save(any(Award.class))).thenReturn(award);

        //when
        AwardDTO responseAwardDTO = awardService.updateAwardById(awardId, awardDTO);

        //then
        assertsAward(responseAwardDTO);
    }

    @Test
    @DisplayName("Test update award by id Mismatch")
    public void testUpdateAwardByIdMisMatch() {

        //given
        Long awardId = 1L;
        AwardDTO awardDTO = createAwardDTO(awardId);
        when(rewardsProperties.getAwardIdMismatch()).thenReturn("Award id given in URL 2 and payLoad 1 should match");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.updateAwardById(2L, awardDTO));

        //then
        assertEquals("Award id given in URL 2 and payLoad 1 should match", exception.getMessage());
    }

    @Test
    @DisplayName("Test update award by id Empty result")
    public void testUpdateAwardByIdEmpty() {

        //given
        Long awardId = 1L;
        AwardDTO awardDTO = createAwardDTO(awardId);
        Award award = createAward(awardId);
        when(awardRepository.findById(awardId)).thenReturn(Optional.empty());
        when(rewardsProperties.getAwardNotAvailable()).thenReturn("Awards are not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.updateAwardById(awardId, awardDTO));

        //then
        assertEquals("Awards are not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test update award by id DataIntegrityViolation Exception")
    public void testUpdateAwardByIdDataIntegrityViolationException() {

        //given
        Long awardId = 1L;
        AwardDTO awardDTO = createAwardDTO(awardId);
        Award award = createAward(awardId);
        when(awardRepository.findById(awardId)).thenReturn(Optional.of(award));
        when(awardRepository.save(any(Award.class))).thenThrow(new DataIntegrityViolationException("Failed to save Award"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in updateAwardById");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.updateAwardById(awardId, awardDTO));

        //then
        assertEquals("Failed to save Award", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete award by id")
    public void testDeleteAwardById() {

        //given
        Long awardId = 1L;
        Award award = createAward(awardId);
        Award updatedAward = createAwardIsActiveFalse(awardId);
        when(awardRepository.findById(awardId)).thenReturn(Optional.of(award));
        when(awardRepository.save(any(Award.class))).thenReturn(award);

        //when
        awardService.deleteAwardById(awardId);

        //then
        assertEquals(1L,updatedAward.getId());
        assertFalse(updatedAward.getIsActive());

    }

    @Test
    @DisplayName("Test delete award by id DataIntegrityViolationException")
    public void testDeleteAwardByIdDataIntegrityViolationException() {

        //given
        Long awardId = 1L;
        Award award = createAward(awardId);
        when(awardRepository.findById(awardId)).thenReturn(Optional.of(award));
        when(awardRepository.save(any(Award.class))).thenThrow(new DataIntegrityViolationException("Failed to save the Award"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in deleteAwardById");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.deleteAwardById(awardId));

        //then
        assertEquals("Failed to save the Award", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete award by id empty result")
    public void testDeleteAwardByIdEmpty() {

        //given
        Long awardId = 1L;
        when(awardRepository.findById(awardId)).thenReturn(Optional.empty());
        when(rewardsProperties.getAwardNotAvailable()).thenReturn("Awards are not present in the system");
        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardService.deleteAwardById(awardId));

        //then
        assertEquals("Awards are not present in the system", exception.getMessage());
    }

    private void assertsAward(AwardDTO responseAwardDTO) {
        assertNotNull(responseAwardDTO);
        assertEquals(1L, responseAwardDTO.getId());
        assertEquals("Best Organization Support - The Atlas", responseAwardDTO.getName());
        assertEquals("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation."
                , responseAwardDTO.getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team."
                , responseAwardDTO.getCriteria());
        assertEquals(1L, responseAwardDTO.getFrequency().getId());
        assertTrue(responseAwardDTO.getIsActive());
        assertEquals("SYSTEM", responseAwardDTO.getCreatedBy());
        assertEquals("SYSTEM", responseAwardDTO.getUpdatedBy());
    }


}
