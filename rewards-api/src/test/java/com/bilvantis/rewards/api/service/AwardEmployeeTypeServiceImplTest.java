package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.impl.AwardEmployeeTypesServiceImpl;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.api.validation.AwardEmployeeTypesValidation;
import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import com.bilvantis.rewards.dao.data.repository.AwardEmployeeTypesRepository;
import com.bilvantis.rewards.data.model.AwardEmployeeTypesDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collections;
import java.util.Optional;

import static com.bilvantis.rewards.api.util.AwardEmployeeTypesTestSupport.*;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.ID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Award Employee Types Service Tests")
public class AwardEmployeeTypeServiceImplTest {
    @InjectMocks
    private AwardEmployeeTypesServiceImpl awardEmployeeTypesService;

    @Mock
    private AwardEmployeeTypesRepository awardEmployeeTypesRepository;

    @Mock
    private RewardsProperties rewardsProperties;

    @Mock
    private AwardEmployeeTypesValidation<AwardEmployeeTypesDTO, Long> awardEmployeeTypesValidationImpl;

    @Test
    @DisplayName("Test get All Award Employee Types When Data Available")
    void testGetAllAwardEmployeeTypesWhenDataAvailable() {

        //given
        Page<AwardEmployeeTypes> awardEmployeeTypesPageData = createAwardEmployeeTypesPageData(Collections.singletonList(1L));
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(PageRequest.of(1, 10));
        when(awardEmployeeTypesRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(awardEmployeeTypesPageData);

        //when
        Page<AwardEmployeeTypesDTO> page = awardEmployeeTypesService.getAllAwardEmployeeTypes(1, 10, ID, ID, ID);

        //then
        assertEquals(1, page.getContent().size());
        assertEquals(1L, page.getContent().get(0).getEligibleEmployeeType().getId());
        assertEquals(1L, page.getContent().get(0).getNomineeEmployeeType().getId());
        assertEquals(1L, page.getContent().get(0).getAward().getId());
        assertEquals("SYSTEM", page.getContent().get(0).getUpdatedBy());
        assertEquals("SYSTEM", page.getContent().get(0).getCreatedBy());
        assertTrue(page.getContent().get(0).getIsActive());
    }

    @Test
    @DisplayName("Test when page doesn't exists")
    public void testGetAllAwardEmployeeTypesAsEmpty() {

        //given
        when(awardEmployeeTypesRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());
        when(rewardsProperties.getAwardEmployeeTypesNotAvailable()).thenReturn("AwardEmployeeTypes are not present in the system");
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(PageRequest.of(1, 1));

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.getAllAwardEmployeeTypes(1, 10, ID, ID, ID));

        //then
        assertEquals("AwardEmployeeTypes are not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all AwardEmployeeTypes with DataIntegrityViolation exception")
    public void testGetAllAwardEmployeeTypesWithDataIntegrityViolationException() {

        //given
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(PageRequest.of(0, 10));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in get all AwardEmployeeTypes");
        when(awardEmployeeTypesRepository.findAll(any(Specification.class), any(PageRequest.class))).thenThrow(new DataIntegrityViolationException("Exception occurred while getting all AwardEmployeeTypes"));

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.getAllAwardEmployeeTypes(1, 10, ID, ID, ID));

        //then
        assertEquals("Exception occurred while getting all AwardEmployeeTypes", exception.getMessage());
    }

    @Test
    @DisplayName("Test method for the get  AwardEmployee Types By Id")
    public void testGetAwardEmployeeTypesById() {

        //given
        AwardEmployeeTypes awardEmployeeTypes = createAwardEmployeeTypesById(ID);
        when(awardEmployeeTypesRepository.findById(ID)).thenReturn(Optional.of(awardEmployeeTypes));

        //when
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = awardEmployeeTypesService.getAwardEmployeeTypesById(ID);

        //then
        assertsAwardEmployeeTypes(awardEmployeeTypesDTO);
    }

    @Test
    @DisplayName("Test get AwardEmployee Types with unavailable id")
    public void testEmployeeTypeWithUnavailableAwardId() {

        //given
        when(rewardsProperties.getAwardEmployeeNotFound()).thenReturn("AwardEmployeeTypes is not available for given id: 2");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.getAwardEmployeeTypesById(ID));

        //then
        assertEquals("AwardEmployeeTypes is not available for given id: 2", exception.getMessage());
    }

    @Test
    @DisplayName("Test get employee by ID with null")
    public void testAwardEmployeeTypesWithNullAwardEmployeeTypesId() {

        //given
        when(rewardsProperties.getAwardEmployeeNotFound()).thenReturn("AwardEmployeeTypes is not available for given id: null");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.getAwardEmployeeTypesById(null));

        //then
        assertEquals("AwardEmployeeTypes is not available for given id: null", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all AwardEmployeeTypes by id DataIntegrityViolation Exception")
    public void testGetAwardEmployeeTypesByIdResultDataIntegrityViolationException() {

        //given
        when(awardEmployeeTypesRepository.findById(ID)).thenThrow(new DataIntegrityViolationException("AwardEmployeeTypes details not present in the system"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in repository while fetching the data");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.getAwardEmployeeTypesById(ID));

        //then
        assertEquals("AwardEmployeeTypes details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test create award employee types")
    public void testCreateAwardEmployeeTypes() {

        //given
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = createAwardEmployeeTypesDTO(ID);
        AwardEmployeeTypes awardEmployeeTypes = createAwardEmployeeTypes();
        doNothing().when(awardEmployeeTypesValidationImpl).validatingAwardEmployeeTypeByAwardAndEligibleEmployeeTypeAndNomineeEmployeeType(awardEmployeeTypesDTO);
        when(awardEmployeeTypesRepository.save(any(AwardEmployeeTypes.class))).thenReturn(awardEmployeeTypes);

        //when
        AwardEmployeeTypesDTO responseAwardEmployeeTypesDTO = awardEmployeeTypesService.createAwardEmployeeTypes(awardEmployeeTypesDTO);

        //then
        assertsAwardEmployeeTypes(responseAwardEmployeeTypesDTO);
    }

    @Test
    @DisplayName("Test create award employee types DataIntegrityViolation Exception")
    public void testCreateAwardEmployeeTypesDataIntegrityViolationException() {

        //given
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = createAwardEmployeeTypesDTO(ID);
        doNothing().when(awardEmployeeTypesValidationImpl).validatingAwardEmployeeTypeByAwardAndEligibleEmployeeTypeAndNomineeEmployeeType(awardEmployeeTypesDTO);
        when(awardEmployeeTypesRepository.save(any(AwardEmployeeTypes.class))).thenThrow(new DataIntegrityViolationException("Failed to save AwardEmployeeTypes"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in AwardEmployeeTypes");
        when(rewardsProperties.getAwardEmployeeTypeSaveFailed()).thenReturn("Failed to save AwardEmployeeTypes");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.createAwardEmployeeTypes(awardEmployeeTypesDTO));

        //then
        assertEquals("Failed to save AwardEmployeeTypes", exception.getMessage());
    }

    @Test
    @DisplayName("Test update award employee types by id")
    public void testUpdateAwardEmployeeTypesById() {

        //given
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = updateAwardEmployeeTypesDTO(ID);
        AwardEmployeeTypes awardEmployeeTypes = createAwardEmployeeTypes();
        when(awardEmployeeTypesRepository.findById(ID)).thenReturn(Optional.of(awardEmployeeTypes));
        when(awardEmployeeTypesRepository.save(any(AwardEmployeeTypes.class))).thenReturn(awardEmployeeTypes);

        //when
        awardEmployeeTypesService.updateAwardEmployeeTypesById(ID, awardEmployeeTypesDTO);

        //then
        assertEquals(1L, awardEmployeeTypesDTO.getId());
        assertEquals(1L, awardEmployeeTypesDTO.getEligibleEmployeeType().getId());
        assertEquals(2L, awardEmployeeTypesDTO.getNomineeEmployeeType().getId());
        assertEquals(1L, awardEmployeeTypesDTO.getAward().getId());
        assertEquals("Jaya", awardEmployeeTypesDTO.getUpdatedBy());
        assertEquals("Jaya", awardEmployeeTypesDTO.getCreatedBy());
        assertTrue(awardEmployeeTypesDTO.getIsActive());
    }

    @Test
    @DisplayName("Test update award employee types  by id Mismatch")
    public void testUpdateAwardEmployeeTypesByIdMisMatch() {

        //given
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = updateAwardEmployeeTypesDTO(ID);
        when(rewardsProperties.getAwardEmployeeTypeIdMismatch()).thenReturn("AwardEmployeeTypes id given in URL 2 and payLoad 1 should match");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.updateAwardEmployeeTypesById(2L, awardEmployeeTypesDTO));

        //then
        assertEquals("AwardEmployeeTypes id given in URL 2 and payLoad 1 should match", exception.getMessage());
    }

    @Test
    @DisplayName("Test update award employee types by id Empty result")
    public void testUpdateAwardEmployeeTypesByIdEmpty() {

        //given
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = updateAwardEmployeeTypesDTO(ID);
        when(rewardsProperties.getAwardEmployeeTypesNotAvailable()).thenReturn("AwardEmployeeTypes are not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.updateAwardEmployeeTypesById(ID, awardEmployeeTypesDTO));

        //then
        assertEquals("AwardEmployeeTypes are not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test update award employee types by id DataIntegrityViolation Exception")
    public void testUpdateAwardEmployeeTypesByIdDataIntegrityViolationException() {

        //given
        AwardEmployeeTypesDTO awardEmployeeTypesDTO = updateAwardEmployeeTypesDTO(ID);
        AwardEmployeeTypes awardEmployeeTypes = createAwardEmployeeTypes();
        when(awardEmployeeTypesRepository.findById(ID)).thenReturn(Optional.of(awardEmployeeTypes));
        when(awardEmployeeTypesRepository.save(any(AwardEmployeeTypes.class))).thenThrow(new DataIntegrityViolationException("Failed to save AwardEmployeeTypes"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in updateAwardEmployeeTypesById");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.updateAwardEmployeeTypesById(ID, awardEmployeeTypesDTO));

        //then
        assertEquals("Failed to save AwardEmployeeTypes", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete award employee types by id")
    public void testDeleteAwardEmployeeTypesById() {

        //given
        AwardEmployeeTypes awardEmployeeTypesById = createAwardEmployeeTypesById(ID);
        AwardEmployeeTypes deleteAwardEmployeeType = createAwardEmployeeTypeISActiveFalse(ID);
        when(awardEmployeeTypesRepository.findById(ID)).thenReturn(Optional.of(awardEmployeeTypesById));
        when(awardEmployeeTypesRepository.save(Mockito.any(AwardEmployeeTypes.class))).thenReturn(awardEmployeeTypesById);

        //when and then
        assertDoesNotThrow(() -> awardEmployeeTypesService.deleteAwardEmployeeTypesById(ID));
        assertEquals(1L, deleteAwardEmployeeType.getId());
        assertEquals(1L, deleteAwardEmployeeType.getEligibleEmployeeType().getId());
        assertEquals(2L, deleteAwardEmployeeType.getNomineeEmployeeType().getId());
        assertEquals(1L, deleteAwardEmployeeType.getAward().getId());
        assertEquals("SYSTEM", deleteAwardEmployeeType.getUpdatedBy());
        assertEquals("SYSTEM", deleteAwardEmployeeType.getCreatedBy());
        assertFalse(deleteAwardEmployeeType.getIsActive());

    }

    @Test
    @DisplayName("Test delete non-existent award employee types by ID")
    public void testDeleteNonExistentEmployeeById() {

        //given
        when(awardEmployeeTypesRepository.findById(ID)).thenReturn(Optional.empty());
        when(rewardsProperties.getAwardEmployeeTypesNotAvailable()).thenReturn("AwardEmployeeTypes details not present in the system: 2");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.deleteAwardEmployeeTypesById(ID));

        //then
        assertEquals("AwardEmployeeTypes details not present in the system: 2", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete award employee types DataIntegrityViolation Exception by ID")
    public void testDeleteAwardEmployeeTypesDataIntegrityViolationException() {

        //given
        AwardEmployeeTypes awardEmployeeTypesById = createAwardEmployeeTypesById(ID);
        when(awardEmployeeTypesRepository.findById(ID)).thenReturn(Optional.of(awardEmployeeTypesById));
        when(awardEmployeeTypesRepository.save(awardEmployeeTypesById)).thenThrow(new DataIntegrityViolationException("Failed to delete AwardEmployeeTypes"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in deleteEmployeeById");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardEmployeeTypesService.deleteAwardEmployeeTypesById(ID));

        //then
        assertEquals("Failed to delete AwardEmployeeTypes", exception.getMessage());
    }
    private static void assertsAwardEmployeeTypes(AwardEmployeeTypesDTO awardEmployeeTypesDTO) {
        assertEquals(1L, awardEmployeeTypesDTO.getId());
        assertEquals(1L, awardEmployeeTypesDTO.getEligibleEmployeeType().getId());
        assertEquals(2L, awardEmployeeTypesDTO.getNomineeEmployeeType().getId());
        assertEquals(1L, awardEmployeeTypesDTO.getAward().getId());
        assertEquals("SYSTEM", awardEmployeeTypesDTO.getUpdatedBy());
        assertEquals("SYSTEM", awardEmployeeTypesDTO.getCreatedBy());
        assertTrue(awardEmployeeTypesDTO.getIsActive());
    }
}


