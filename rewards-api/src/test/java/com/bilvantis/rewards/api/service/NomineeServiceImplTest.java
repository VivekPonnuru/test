package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.service.impl.NomineeServiceImpl;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.AwardEmployeeTypes;
import com.bilvantis.rewards.dao.data.model.Nominee;
import com.bilvantis.rewards.dao.data.repository.AwardEmployeeTypesRepository;
import com.bilvantis.rewards.dao.data.repository.NomineeRepository;
import com.bilvantis.rewards.data.model.AwardDTO;
import com.bilvantis.rewards.data.model.EmployeeDTO;
import com.bilvantis.rewards.data.model.EmployeeTypeDTO;
import com.bilvantis.rewards.data.model.NomineeDTO;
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

import static com.bilvantis.rewards.api.util.AwardEmployeeTypesTestSupport.createAwardEmployeeTypes;
import static com.bilvantis.rewards.api.util.NomineeTestSupport.createNominee;
import static com.bilvantis.rewards.api.util.NomineeTestSupport.createNomineeDTO;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Nominee service Tests")
public class NomineeServiceImplTest {
    @InjectMocks
    private NomineeServiceImpl nomineeService;
    @Mock
    private NomineeRepository nomineeRepository;
    @Mock
    private AwardEmployeeTypesRepository awardEmployeeTypesRepository;
    @Mock
    private RewardsProperties rewardsProperties;

    @Test
    @DisplayName("Test create Nominee")
    public void testCreateNominee()
    {
        //given
        NomineeDTO nomineeDTO=createNomineeDTO(NOMINEE_ID_1);
        AwardDTO award = nomineeDTO.getAward();
        EmployeeDTO nominatedByEmployee = nomineeDTO.getNominatedByEmployee();
        when(awardEmployeeTypesRepository.findAllByAward_Id(award.getId())).thenReturn(Collections.singletonList(createAwardEmployeeTypes()));
        when(nomineeRepository.findFirstByAward_IdAndQuarter_IdAndNominatedByEmployee_IdOrderByCreatedDateDesc(
                award.getId(), nomineeDTO.getQuarter().getId(), nominatedByEmployee.getId())).thenReturn(createNominee(NOMINEE_ID_1));
        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> nomineeService.createNominee(nomineeDTO));

        //then
        assertEquals(1L,nomineeDTO.getId());
        assertEquals(1L, nomineeDTO.getNomineeEmployee().getId());
        assertEquals(1L,nomineeDTO.getNominatedByEmployee().getId());
        assertEquals(1L,nomineeDTO.getAward().getId());
        assertEquals(1L,nomineeDTO.getQuarter().getId());
        assertEquals("Pooja",nomineeDTO.getCreatedBy());
        assertEquals("Pooja",nomineeDTO.getUpdatedBy());
        assertTrue(nomineeDTO.getIsActive());
        assertEquals("test",nomineeDTO.getComments());
        assertEquals(2f,nomineeDTO.getAverageRating());
    }

    @Test
    @DisplayName("Test check for monthly award get already nominated")
    public void testCheckForMonthlyAwardGetAlreadyNominated() {

        //given
        when(awardEmployeeTypesRepository.findAllByAward_Id(Mockito.anyLong())).thenReturn(Collections.singletonList(createAwardEmployeeTypes()));
        when(nomineeRepository.findFirstByAward_IdAndQuarter_IdAndNominatedByEmployee_IdOrderByCreatedDateDesc(
                Mockito.anyLong(), Mockito.anyLong(), Mockito.anyLong())).thenReturn(createNominee(NOMINEE_ID_1));
        when(rewardsProperties.getAlreadyNominated()).thenReturn("You have already nominated for this award");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> nomineeService.createNominee(createNomineeDTO(NOMINEE_ID_1)));

        //then
        assertEquals("You have already nominated for this award", exception.getMessage() );
    }
    @Test
    @DisplayName("Test create Nominee elgible")
    public void testCreateNomineeElgible() {

        //given
        NomineeDTO nomineeDTO=createNomineeDTO(NOMINEE_ID_1);
        AwardDTO award = nomineeDTO.getAward();
        EmployeeDTO nominatedByEmployee = nomineeDTO.getNominatedByEmployee();
        Long employeeTypeId=ID_2;
        EmployeeDTO nomineeEmployee = nomineeDTO.getNomineeEmployee();
        EmployeeTypeDTO employeeType = nomineeEmployee.getEmployeeType();
        employeeType.setId(employeeTypeId);
        AwardEmployeeTypes awardEmployeeTypes = createAwardEmployeeTypes();
        when(awardEmployeeTypesRepository.findAllByAward_Id(NOMINEE_ID_1)).thenReturn(Collections.singletonList(awardEmployeeTypes));
        when(nomineeRepository.findFirstByAward_IdAndQuarter_IdAndNominatedByEmployee_IdOrderByCreatedDateDesc(
                award.getId(), nomineeDTO.getQuarter().getId(), nominatedByEmployee.getId())).thenReturn(null);

        //when and then
        nomineeService.createNominee(nomineeDTO);
    }
    @Test
    @DisplayName("Test create Nominee get Nominee not eligible")
    public void testCreateNomineeGetNomineeNotEligible() {

        //given
        NomineeDTO nomineeDTO=createNomineeDTO(NOMINEE_ID_1);
        AwardDTO award = nomineeDTO.getAward();
        EmployeeDTO nominatedByEmployee = nomineeDTO.getNominatedByEmployee();
        Long employeeTypeId=EMPLOYEETYPE_ID_3;
        EmployeeDTO nomineeEmployee = nomineeDTO.getNomineeEmployee();
        EmployeeTypeDTO employeeType = nomineeEmployee.getEmployeeType();
        employeeType.setId(employeeTypeId);
        AwardEmployeeTypes awardEmployeeTypes = createAwardEmployeeTypes();
        when(awardEmployeeTypesRepository.findAllByAward_Id(NOMINEE_ID_1)).thenReturn(Collections.singletonList(awardEmployeeTypes));
        when(nomineeRepository.findFirstByAward_IdAndQuarter_IdAndNominatedByEmployee_IdOrderByCreatedDateDesc(
                award.getId(), nomineeDTO.getQuarter().getId(), nominatedByEmployee.getId())).thenReturn(null);
        when(rewardsProperties.getNomineeNotEligible()).thenReturn("You are not eligible for this award");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> nomineeService.createNominee(nomineeDTO));

        //then
        assertEquals("You are not eligible for this award",exception.getMessage());
    }
    @Test
    @DisplayName("Test create nominee get nominated by not eligible")
     public void testCreateNomineeGetNominatedByNotEligible() {

        //given
        NomineeDTO nomineeDTO=createNomineeDTO(NOMINEE_ID_1);
        when(rewardsProperties.getNominatedByNotEligible()).thenReturn("You are not eligible for nominating this award");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> nomineeService.createNominee(nomineeDTO));

       //then
        assertEquals("You are not eligible for nominating this award",exception.getMessage());
    }
    @Test
    @DisplayName("Test create Nominee DataIntegrityViolation Exception")
    public void testCreateNomineeDataIntegrityViolationException(){

        //given
        NomineeDTO nomineeDTO=createNomineeDTO(NOMINEE_ID_1);
        AwardDTO award = nomineeDTO.getAward();
        when(awardEmployeeTypesRepository.findAllByAward_Id(award.getId())).thenThrow(new DataIntegrityViolationException("create Nominee failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in createNominee");
        when(rewardsProperties.getNomineeSaveFailed()).thenReturn("Failed to save Nominee");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> nomineeService.createNominee(createNomineeDTO(NOMINEE_ID_1)));

        //then
        assertEquals("Failed to save Nominee",exception.getMessage());
    }
    @Test
    @DisplayName("Test update nominee status to false")
    public void testUpdateNomineeStatusToFalse(){

        //given
        Nominee nominee = createNominee(NOMINEE_ID_1);
        List<Nominee> nomineeList = Collections.singletonList(nominee);
        when(nomineeRepository.findAllByAward_IdAndQuarter_IdAndNomineeEmployee_IdAndIsActive(
                AWARD_ID_3, QUARTER_ID_2, NOMINEE_ID_1, true)).thenReturn(nomineeList);

        //when and then
        nomineeService.updateNomineeStatusToFalse(AWARD_ID_3,QUARTER_ID_2,NOMINEE_ID_1);
    }
}
