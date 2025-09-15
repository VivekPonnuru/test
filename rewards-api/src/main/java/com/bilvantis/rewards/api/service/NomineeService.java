package com.bilvantis.rewards.api.service;


import com.bilvantis.rewards.data.model.NomineeDTO;
import com.bilvantis.rewards.data.model.ReportDTO;
import org.springframework.data.domain.Page;

import java.io.Serializable;
import java.util.List;


public interface NomineeService<I extends NomineeDTO, ID extends Serializable>{



    I createNominee(I nomineeDTO);

    List<I> getAllNomineesForTheAwardAndQuarterAndNomineeAndMonth(ID awardId, ID quarterId, ID nomineeId, Long monthId);

    Page<I> getAllNomineesForReport(ReportDTO reportDTO);
}