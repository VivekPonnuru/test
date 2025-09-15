package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.impl.AwardeesServiceImpl;
import com.bilvantis.rewards.api.service.impl.NomineeServiceImpl;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Award;
import com.bilvantis.rewards.dao.data.model.Awardees;
import com.bilvantis.rewards.dao.data.repository.AwardRepository;
import com.bilvantis.rewards.dao.data.repository.AwardeesRepository;
import com.bilvantis.rewards.data.model.AwardeesDTO;
import org.junit.jupiter.api.Disabled;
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
import java.util.*;

import static com.bilvantis.rewards.api.service.RewardApiConstant.BEST_TEAM;
import static com.bilvantis.rewards.api.service.RewardApiConstant.TEAM;
import static com.bilvantis.rewards.api.util.AwardTestSupport.createAward;
import static com.bilvantis.rewards.api.util.AwardeesServiceImplTestSupport.*;
import static com.bilvantis.rewards.api.util.RewardsApiTestConstant.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Awardee Service Tests")
public class AwardeesServiceImplTest {
    @InjectMocks
    AwardeesServiceImpl awardeesService;

    @Mock
    private RewardsProperties rewardsProperties;

    @Mock
    private NomineeServiceImpl nomineeService;

    @Mock
    private AwardeesRepository awardeesRepository;

    @Mock
    private AwardRepository awardRepository;

    @Test
    @DisplayName("Test method for the get awardee by id")
    public void testGetAwardeeById() {

        //given
        Long awardeeId = ID;
        Awardees mockAwardee = createAwardeeGetById(awardeeId);
        when(awardeesRepository.findById(awardeeId)).thenReturn(Optional.of(mockAwardee));

        //when
        AwardeesDTO awardeesDTO = awardeesService.getAwardeeById(awardeeId);

        //then
        assertEquals(1, awardeesDTO.getId());
        assertEquals(1, awardeesDTO.getEmployee().getId());
        assertEquals("arjun", awardeesDTO.getEmployee().getFirstName());
        assertEquals("pula", awardeesDTO.getEmployee().getLastName());
        assertEquals("test.hello@bivantis.io", awardeesDTO.getEmployee().getEmail());
        assertEquals("0987654321", awardeesDTO.getEmployee().getPhoneNumber());
        assertEquals("admin", awardeesDTO.getEmployee().getCreatedBy());
        assertEquals("admin", awardeesDTO.getEmployee().getUpdatedBy());
        assertEquals("1234", awardeesDTO.getEmployee().getOtp());
        assertEquals(12345L, awardeesDTO.getEmployee().getOtpGenerationTime());
        assertEquals(false, awardeesDTO.getEmployee().getIsAdmin());
        assertEquals(true, awardeesDTO.getEmployee().getIsActive());
        assertEquals(true, awardeesDTO.getEmployee().getFirstTimeUser());
        assertEquals("MTIzNDU2", awardeesDTO.getEmployee().getPassword());
        assertEquals(1, awardeesDTO.getEmployee().getManagerId());
        assertEquals("BTIN100100", awardeesDTO.getEmployee().getEmployeeId());
        assertEquals(1, awardeesDTO.getQuarter().getId());
        assertEquals("Q2", awardeesDTO.getQuarter().getName());
        assertEquals("2023", awardeesDTO.getQuarter().getYear());
        assertEquals(1, awardeesDTO.getAward().getId());
        assertEquals("Best Organization Support - The Atlas", awardeesDTO.getAward().getName());
        assertEquals("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.", awardeesDTO.getAward().getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.", awardeesDTO.getAward().getCriteria());
        assertEquals(true, awardeesDTO.getAward().getIsActive());
        assertEquals("SYSTEM", awardeesDTO.getAward().getCreatedBy());
        assertEquals("SYSTEM", awardeesDTO.getAward().getUpdatedBy());
    }

    @Test
    @DisplayName("Test get awardee with unavailable id")
    public void testEmployeeWithUnavailableAwardeeId() {

        //given
        when(rewardsProperties.getAwardeesNotAvailableForId()).thenReturn("Awardee is not available for given id: 2");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.getAwardeeById(ID_2));

        //then
        assertEquals("Awardee is not available for given id: 2", exception.getMessage());
    }

    @Test
    @DisplayName("Test get employee by ID with null")
    public void testAwardeeWithNullAwardeeId() {

        //given
        when(rewardsProperties.getAwardeeIdNotNull()).thenReturn("Awardee id should not be null or empty");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.getAwardeeById(null));

        //then
        assertEquals("Awardee id should not be null or empty", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all awardees by id DataIntegrityViolation Exception")
    public void testGetAwardeeByIdResultDataIntegrityViolationException() {

        //given
        Long awardeeId = ID;
        when(awardeesRepository.findById(awardeeId)).thenThrow(new DataIntegrityViolationException("Awardee details save failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in repository while fetching the data");
        when(rewardsProperties.getAwardeesNotAvailable()).thenReturn("Awardees details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.getAwardeeById(awardeeId));

        //then
        assertEquals("Awardees details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test update Awardee")
    public void testUpdateAwardee() {

        //given
        Long awardeeId = ID;
        AwardeesDTO mockAwardeeDTO = updatingAwardeeDTO(awardeeId);
        Awardees existingAwardee = createAwardee(awardeeId);
        when(awardeesRepository.findById(awardeeId)).thenReturn(Optional.of(existingAwardee));
        when(awardeesRepository.save(Mockito.any(Awardees.class))).thenReturn(existingAwardee);

        //when
        AwardeesDTO updatedAwardee = awardeesService.updateAwardee(awardeeId, mockAwardeeDTO);

        //then
        assertEquals(1,updatedAwardee .getId());
        assertEquals(1, updatedAwardee.getEmployee().getId());
        assertEquals("arjun", updatedAwardee.getEmployee().getFirstName());
        assertEquals("pula", updatedAwardee.getEmployee().getLastName());
        assertEquals("test.hello@bivantis.io", updatedAwardee.getEmployee().getEmail());
        assertEquals("0987654321", updatedAwardee.getEmployee().getPhoneNumber());
        assertEquals("admin", updatedAwardee.getEmployee().getCreatedBy());
        assertEquals("admin", updatedAwardee.getEmployee().getUpdatedBy());
        assertEquals("1234", updatedAwardee.getEmployee().getOtp());
        assertEquals(12345L, updatedAwardee.getEmployee().getOtpGenerationTime());
        assertEquals(false, updatedAwardee.getEmployee().getIsAdmin());
        assertEquals(true, updatedAwardee.getEmployee().getIsActive());
        assertEquals(true, updatedAwardee.getEmployee().getFirstTimeUser());
        assertEquals("MTIzNDU2", updatedAwardee.getEmployee().getPassword());
        assertEquals(1, updatedAwardee.getEmployee().getManagerId());
        assertEquals("BTIN100100", updatedAwardee.getEmployee().getEmployeeId());
        assertEquals(1, updatedAwardee.getQuarter().getId());
        assertEquals("Q2", updatedAwardee.getQuarter().getName());
        assertEquals("2023", updatedAwardee.getQuarter().getYear());
        assertEquals(1, updatedAwardee.getAward().getId());
        assertEquals("Best Organization Support - The Atlas", updatedAwardee.getAward().getName());
        assertEquals("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.", updatedAwardee.getAward().getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.", updatedAwardee.getAward().getCriteria());
        assertEquals(true, updatedAwardee.getAward().getIsActive());
        assertEquals("SYSTEM", updatedAwardee.getAward().getCreatedBy());
        assertEquals("SYSTEM", updatedAwardee.getAward().getUpdatedBy());
    }

    @Test
    @DisplayName("Test update Awardee with different ID and different payload")
    public void testUpdateAwardeeWithDifferentPayload() {

        //given
        Long awardeeId = ID;
        AwardeesDTO mockAwardeeDTO = updatingAwardeeUnMatchedDTO(awardeeId);
        when(rewardsProperties.getAwardeeIdMismatch()).thenReturn("Awardee id given in URL 1 and payload 1 should match");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.updateAwardee(awardeeId, mockAwardeeDTO));

        //then
        assertEquals("Awardee id given in URL 1 and payload 1 should match", exception.getMessage());
    }

    @Test
    @DisplayName("Test update awardee DataIntegrityViolation Exception")
    public void testUpdateAwardeeDataIntegrityViolationException() {

        //given
        Long awardeeId = ID;
        AwardeesDTO mockAwardeeDTO = updatingAwardeeDTO(awardeeId);
        Awardees awardee = createAwardee(awardeeId);
        when(awardeesRepository.findById(awardeeId)).thenReturn(Optional.of(awardee));
        when(awardeesRepository.save(any(Awardees.class))).thenThrow(new DataIntegrityViolationException("update Awardee failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred while updating Awardee");
        when(rewardsProperties.getAwardeeSaveFailed()).thenReturn("Awardee to save Quarter");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.updateAwardee(awardeeId, mockAwardeeDTO));

        //then
        assertEquals("Awardee to save Quarter", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete Awardees")
    public void testDeleteAwardees() {

        //given
        Long awardId = ID;
        Awardees existingAwardees = createAwardee(awardId);
        when(awardeesRepository.findById(awardId)).thenReturn(Optional.of(existingAwardees));
        when(awardeesRepository.save(Mockito.any(Awardees.class))).thenReturn(existingAwardees);

        //when and then
        assertDoesNotThrow(() -> awardeesService.deleteAwardees(awardId));
    }

    @Test
    @DisplayName("Test delete non-existent Awardee by ID")
    public void testDeleteNonExistentEmployeeById() {

        //given
        Long awardeeId = ID;
        when(awardeesRepository.findById(awardeeId)).thenReturn(Optional.empty());
        when(rewardsProperties.getAwardeesNotAvailable()).thenReturn("Awardees details not present in the system: 2");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.deleteAwardees(awardeeId));

        //then
        assertEquals("Awardees details not present in the system: 2", exception.getMessage());
    }

    @Test
    @DisplayName("Test delete awardee DataIntegrityViolation Exception by ID")
    public void testDeleteAwardeeDataIntegrityViolationException() {

        //given
        Long awardeeId = ID;
        Awardees awardees = createAwardee(awardeeId);
        when(awardeesRepository.findById(awardeeId)).thenReturn(Optional.of(awardees));
        when(awardeesRepository.save(awardees)).thenThrow(new DataIntegrityViolationException("Failed to delete awardee"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in deleteEmployeeById");
        when(rewardsProperties.getAwardeesNotAvailable()).thenReturn("Awardees details not present in the system");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.deleteAwardees(awardeeId));

        //then
        assertEquals("Awardees details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test create awardee")
    public void testCreateAwardee() {

        //given
        Long awardeeId = ID;
        AwardeesDTO awardeesDTO = creatingAwardeeDTO(awardeeId);
        List<Awardees> awardeesList = createAwardeeList(awardeeId);
        List<AwardeesDTO> awardeesDTOList = new ArrayList<>();
        awardeesDTOList.add(awardeesDTO);
        when(awardeesRepository.saveAll(anyList())).thenReturn(awardeesList);

        //when
        List<AwardeesDTO> awardeesDTOLists = awardeesService.createAwardee(awardeesDTOList);

        //then
        assertFalse(awardeesDTOLists.isEmpty());
        assertEquals(1, awardeesDTOLists.get(0).getId());
        assertEquals("arjun", awardeesDTOLists.get(0).getEmployee().getFirstName());
        assertEquals("pula", awardeesDTOLists.get(0).getEmployee().getLastName());
        assertEquals("test.hello@bivantis.io", awardeesDTOLists.get(0).getEmployee().getEmail());
        assertEquals("0987654321", awardeesDTOLists.get(0).getEmployee().getPhoneNumber());
        assertEquals("admin", awardeesDTOLists.get(0).getEmployee().getCreatedBy());
        assertEquals("admin", awardeesDTOLists.get(0).getEmployee().getUpdatedBy());
        assertEquals("1234", awardeesDTOLists.get(0).getEmployee().getOtp());
        assertEquals(12345L, awardeesDTOLists.get(0).getEmployee().getOtpGenerationTime());
        assertEquals(false, awardeesDTOLists.get(0).getEmployee().getIsAdmin());
        assertEquals(true, awardeesDTOLists.get(0).getEmployee().getIsActive());
        assertEquals(true, awardeesDTOLists.get(0).getEmployee().getFirstTimeUser());
        assertEquals("MTIzNDU2", awardeesDTOLists.get(0).getEmployee().getPassword());
        assertEquals(1, awardeesDTOLists.get(0).getEmployee().getManagerId());
        assertEquals("BTIN100100", awardeesDTOLists.get(0).getEmployee().getEmployeeId());
        assertEquals(1, awardeesDTOLists.get(0).getQuarter().getId());
        assertEquals("Q2", awardeesDTOLists.get(0).getQuarter().getName());
        assertEquals("2023", awardeesDTOLists.get(0).getQuarter().getYear());
        assertEquals("Best Organization Support - The Atlas", awardeesDTOLists.get(0).getAward().getName());
        assertEquals("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.", awardeesDTOLists.get(0).getAward().getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.", awardeesDTOLists.get(0).getAward().getCriteria());
        assertEquals(true, awardeesDTOLists.get(0).getAward().getIsActive());
        assertEquals("SYSTEM", awardeesDTOLists.get(0).getAward().getCreatedBy());
        assertEquals("SYSTEM", awardeesDTOLists.get(0).getAward().getUpdatedBy());
    }
    @Test
    @DisplayName("Test create Awardee with Team Name")
    public void testCreateAwardeeWithTeamName(){

        //given
        AwardeesDTO awardeesDTO = creatingAwardeeDTO(ID);
        Awardees awardee = createAwardee(ID);
        Award award = createAward(ID);
        when(awardRepository.findByName(BEST_TEAM)).thenReturn(award);
        when(awardeesRepository.save(any())).thenReturn(awardee);

        //when
        AwardeesDTO awardeeWithTeamName = awardeesService.createAwardeeWithTeamName(awardeesDTO);

        //then
        assertEquals(1L, awardeeWithTeamName.getId());
        assertEquals(1L, awardeeWithTeamName.getAward().getId());
        assertEquals(1L, awardeeWithTeamName.getQuarter().getId());
    }
    @Test
    @DisplayName("Test check awardee is already been awarded to employee ")
    public void testCreateAwardeeForNewEmployee() {

        //given
        Long awardeeId = ID;
        AwardeesDTO awardeeDTO = updatingAwardeeDTO(awardeeId);
        Awardees existingAwardee = createAwardeeEmployee(awardeeId);
        List<AwardeesDTO> awardeesList = Arrays.asList(awardeeDTO);
        when(awardeesRepository.findByEmployeeAndAwardAndQuarter(any(), any(), any())).thenReturn(existingAwardee);
        when(rewardsProperties.getAwardeeAlreadyNominated()).thenReturn("Ram is already awarded for Spot Award for Q3");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.createAwardee(awardeesList));

        //then
        assertEquals("Ram is already awarded for Spot Award for Q3", exception.getMessage());
    }

    @Test
    @DisplayName("Test check awardee is already been awarded to employee ")
    public void testUpdateAwardeeStatusToFalse() {

        //given
        AwardeesDTO awardeeDTO = updatingAwardeeDTO(ID);
        Awardees awardee=createAwardee(ID);
        List<Awardees> awardees=new ArrayList<>();
        awardees.add(awardee);
        List<AwardeesDTO> awardeesList = new ArrayList<>();
        awardeesList.add(awardeeDTO);
        Iterable<Awardees> savedAwardees=awardees;
        when(awardeesRepository.saveAll(anyList())).thenReturn(savedAwardees);
        doNothing().when(nomineeService).updateNomineeStatusToFalse(ID, ID, ID);
        //when
        List<AwardeesDTO> awardeesDTOList = awardeesService.createAwardee(awardeesList);

        //then
        assertTrue(awardeesDTOList.get(0).getAward().getIsActive());
    }
    @Test
    @DisplayName("Test check awardee is already been awarded to employee monthly")
    public void testUpdateAwardeeStatusToFalseWithMonthly() {

        //given
        AwardeesDTO awardeeDTO = updatingAwardeeDTO(ID);
        awardeeDTO.getAward().getFrequency().setName("Monthly");
        Awardees awardee=createAwardee(ID);
        List<Awardees> awardees=new ArrayList<>();
        awardees.add(awardee);
        List<AwardeesDTO> awardeesList = new ArrayList<>();
        awardeesList.add(awardeeDTO);
        Iterable<Awardees> savedAwardees=awardees;
        when(awardeesRepository.saveAll(anyList())).thenReturn(savedAwardees);
        doNothing().when(nomineeService).updateNomineeStatusToFalse(ID, ID, ID);
        //when
        List<AwardeesDTO> awardeesDTOList = awardeesService.createAwardee(awardeesList);

        //then
        assertTrue(awardeesDTOList.get(0).getAward().getIsActive());
    }
    @Test
    @DisplayName("Test check awardee is already been awarded to employee ")
    public void testUpdateAwardeeStatusToFalse1() {

        //given
        AwardeesDTO awardeeDTO = updatingAwardeeDTOWithMonth(ID);
        awardeeDTO.getAward().getFrequency().setName("Monthly");
        Awardees awardee=createAwardee(ID);
        List<Awardees> awardees=new ArrayList<>();
        awardees.add(awardee);
        List<AwardeesDTO> awardeesList = new ArrayList<>();
        awardeesList.add(awardeeDTO);
        Iterable<Awardees> savedAwardees=awardees;
        when(awardeesRepository.saveAll(anyList())).thenReturn(savedAwardees);

        //when
        List<AwardeesDTO> awardeesDTOList = awardeesService.createAwardee(awardeesList);

        //then
        assertTrue(awardeesDTOList.get(0).getAward().getIsActive());
    }
    @Test
    @DisplayName("Test create Awardee DataIntegrityViolation Exception")
    public void testCreateAwardeeDataIntegrityViolationException() {

        //given
        Long awardeeId = ID;
        List<AwardeesDTO> awardeeDTO = createListOfAwardees(awardeeId);
        List<Awardees> awardeesList = createAwardeeList(awardeeId);
        Iterable<Awardees> savedAwardees = createAwardeeIterableList(awardeesList);
        when(awardeesRepository.saveAll(anyList())).thenThrow(new DataIntegrityViolationException("create awardee failed"));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in while creating awardee");
        when(rewardsProperties.getAwardeesSaveFailed()).thenReturn("Failed to save Awardees");

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.createAwardee(awardeeDTO));

        //then
        assertEquals("Failed to save Awardees", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all awardees")
    public void testGetAllAwardees() {

        //given
        Page<Awardees> awardeesPages = createAwardeePageData(Collections.singletonList(1L));
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(PageRequest.of(1, 10));
        when(awardeesRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(awardeesPages);

        //when
        Page<AwardeesDTO> page = awardeesService.getAllAwardees(1, 10, EMP_ID, ID, QUARTER_ID_1, ID);

        //then
        assertEquals(1, page.getContent().size());
        assertEquals("arjun", page.getContent().get(0).getEmployee().getFirstName());
        assertEquals("pula", page.getContent().get(0).getEmployee().getLastName());
        assertEquals("test.hello@bivantis.io", page.getContent().get(0).getEmployee().getEmail());
        assertEquals("0987654321", page.getContent().get(0).getEmployee().getPhoneNumber());
        assertEquals("admin", page.getContent().get(0).getEmployee().getCreatedBy());
        assertEquals("admin", page.getContent().get(0).getEmployee().getUpdatedBy());
        assertEquals("1234", page.getContent().get(0).getEmployee().getOtp());
        assertEquals(12345L, page.getContent().get(0).getEmployee().getOtpGenerationTime());
        assertEquals(false, page.getContent().get(0).getEmployee().getIsAdmin());
        assertEquals(true, page.getContent().get(0).getEmployee().getIsActive());
        assertEquals(true, page.getContent().get(0).getEmployee().getFirstTimeUser());
        assertEquals("MTIzNDU2", page.getContent().get(0).getEmployee().getPassword());
        assertEquals(1, page.getContent().get(0).getEmployee().getManagerId());
        assertEquals("BTIN100100", page.getContent().get(0).getEmployee().getEmployeeId());
        assertEquals(1, page.getContent().get(0).getQuarter().getId());
        assertEquals("Q2", page.getContent().get(0).getQuarter().getName());
        assertEquals("2023", page.getContent().get(0).getQuarter().getYear());
        assertEquals("Best Organization Support - The Atlas", page.getContent().get(0).getAward().getName());
        assertEquals("This award is given to an individual that has provided exceptional support and assistance to the organization as a whole. This award recognizes the individual outstanding contributions to the success of the organization by providing effective support services that help the organization achieve its goals. The award is typically given as a way to acknowledge and celebrate the individual achievements and to show appreciation for their hard work and dedication. It can serve as a valuable tool for the individual in their career development and can help to build their confidence and motivation.", page.getContent().get(0).getAward().getDescription());
        assertEquals("Helping or guiding among peers with the team. Should carry professional attitude – respect each other. Should provide support in any team building activity. Participate in the execution of at least one team event. Design /Develop and conduct at least 1 training per qtr (By Proactively creating opportunity). Conduct internal knowledge sharing sessions for team.", page.getContent().get(0).getAward().getCriteria());
        assertEquals(true, page.getContent().get(0).getAward().getIsActive());
        assertEquals("SYSTEM", page.getContent().get(0).getAward().getCreatedBy());
        assertEquals("SYSTEM", page.getContent().get(0).getAward().getUpdatedBy());
    }

    @Test
    @Disabled
    @DisplayName("Test when page doesn't exists")
    public void testGetAllAwardeesWithResourceNotFoundException() {

        //given
        String empId = EMP_ID;
        Long awardId = ID;
        Long quarterId = QUARTER_ID_1;
        Page<Awardees> mockPage = createAwardeePageData(Collections.emptyList());
        when(awardeesRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(Page.empty());
        //  when(CollectionUtils.isNotEmpty(any())).thenReturn(false);
        when(rewardsProperties.getAwardeesNotAvailable()).thenReturn("Awardees details not present in the system");
        when(rewardsProperties.getPageRequest(1, 1)).thenReturn(PageRequest.of(1, 1));

        //when
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> awardeesService
                .getAllAwardees(1, 10, empId, awardId, quarterId,ID));

        //then
        assertEquals(" Awardees details not present in the system", exception.getMessage());
    }

    @Test
    @DisplayName("Test get all awardees with DataIntegrityViolation exception")
    public void testGetAllAwardeesWithDataIntegrityViolationException() {

        //given
        Page<Awardees> mockPage = createAwardeePageData(Collections.singletonList(1L));
        when(rewardsProperties.getPageRequest(anyInt(), anyInt())).thenReturn(PageRequest.of(0, 10));
        when(rewardsProperties.getExceptionErrorMessage()).thenReturn("Exception occurred in get all awardees");
        when(awardeesRepository.findAll(any(Specification.class), any(PageRequest.class))).thenThrow(
                new DataIntegrityViolationException("Exception occurred while getting all awardees"));

        //when
        ApplicationException exception = assertThrows(ApplicationException.class, () -> awardeesService.getAllAwardees(
                1, 10, EMP_ID, ID, QUARTER_ID_1, ID));

        //then
        assertEquals("Exception occurred while getting all awardees", exception.getMessage());
    }
}
