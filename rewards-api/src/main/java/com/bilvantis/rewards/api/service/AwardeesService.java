package com.bilvantis.rewards.api.service;

import com.bilvantis.rewards.data.model.AwardeesDTO;
import com.bilvantis.rewards.data.model.ReportDTO;
import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.List;

public interface AwardeesService<I extends AwardeesDTO, ID extends Serializable> {

    List<I> createAwardee(List<I> awardees);

    Page<AwardeesDTO> getAllAwardees(Integer pageNumber, Integer pageSize, String employeeId, Long awardId, Long quarterId, Long month);

    Page<AwardeesDTO> getAllAwardees(ReportDTO reportDTO);
    I getAwardeeById(ID id);

    I updateAwardee(ID id, I awardeesDTO);

    void deleteAwardees(ID id);

    List<I> fetchAwardeesFromDatabase(ID awardId, ID quarterId, Integer month);

    I createAwardeeWithTeamName(AwardeesDTO awardeesDTO);
}
