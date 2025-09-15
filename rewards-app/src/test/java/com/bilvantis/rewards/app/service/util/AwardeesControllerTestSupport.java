package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.data.model.AwardeesDTO;

import java.util.Date;

import static com.bilvantis.rewards.app.service.util.AwardControllerTestSupport.createAwardDTO;
import static com.bilvantis.rewards.app.service.util.EmployeeControllerTestSupport.createEmployeeDTOForControllerTest;
import static com.bilvantis.rewards.app.service.util.EmployeeControllerTestSupport.updateEmployeeDTOForControllerTest;
import static com.bilvantis.rewards.app.service.util.QuarterControllerTestSupport.createQuarterDTO;

public class AwardeesControllerTestSupport {
    public static AwardeesDTO createAwardeesDTOForControllerTest(Long id) {
        AwardeesDTO awardeesDTO = new AwardeesDTO();
        awardeesDTO.setId(id);
        awardeesDTO.setEmployee(createEmployeeDTOForControllerTest(id));
        awardeesDTO.setAward(createAwardDTO(id));
        awardeesDTO.setQuarter(createQuarterDTO(id));
        awardeesDTO.setCreatedBy("admin");
        awardeesDTO.setCreatedDate(new Date());
        awardeesDTO.setUpdatedBy("admin");
        awardeesDTO.setUpdatedDate(new Date());
        return awardeesDTO;
    }

    public static AwardeesDTO updateAwardeesDTOForControllerTest(Long id) {
        AwardeesDTO awardeesDTO = new AwardeesDTO();
        awardeesDTO.setId(id);
        awardeesDTO.setEmployee(updateEmployeeDTOForControllerTest(id));
        awardeesDTO.setAward(createAwardDTO(id));
        awardeesDTO.setQuarter(createQuarterDTO(id));
        awardeesDTO.setCreatedBy("admin");
        awardeesDTO.setCreatedDate(new Date());
        awardeesDTO.setUpdatedBy("admin");
        awardeesDTO.setUpdatedDate(new Date());
        return awardeesDTO;
    }

}
