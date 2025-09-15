package com.bilvantis.rewards.app.service.util;

import com.bilvantis.rewards.api.exception.ErrorResponse;
import com.bilvantis.rewards.app.service.model.RewardsResponseDTO;
import org.springframework.util.ObjectUtils;

import java.util.List;

public class RewardsRequestResponseBuilder {

    public static RewardsResponseDTO buildResponseDTO(Object body, Integer pageNumber, Integer size,
                                                      Integer totalPages, List<ErrorResponse> errors,
                                                      String status) {

        RewardsResponseDTO responseDTO = new RewardsResponseDTO();
        responseDTO.setBody(body);
        responseDTO.setStatus(status);
        responseDTO.setErrors(errors);
        responseDTO.setPageNo(pageNumber);
        responseDTO.setPerPage(size);
        responseDTO.setTotalPages(totalPages);
        return responseDTO;
    }

    public static ErrorResponse buildErrorDTO(String errorMessage, String fieldId) {
        return new ErrorResponse((ObjectUtils.isEmpty(errorMessage) ? RewardAppConstant.NA : errorMessage),
                (ObjectUtils.isEmpty(fieldId) ? RewardAppConstant.NA : fieldId));
    }
}
