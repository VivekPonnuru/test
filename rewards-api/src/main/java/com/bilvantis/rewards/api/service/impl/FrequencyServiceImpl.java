package com.bilvantis.rewards.api.service.impl;

import com.bilvantis.rewards.api.exception.ApplicationException;
import com.bilvantis.rewards.api.exception.ResourceNotFoundException;
import com.bilvantis.rewards.api.service.FrequencyService;
import com.bilvantis.rewards.api.util.FrequencySupport;
import com.bilvantis.rewards.api.util.RewardsProperties;
import com.bilvantis.rewards.dao.data.model.Frequency;
import com.bilvantis.rewards.dao.data.repository.FrequencyRepository;
import com.bilvantis.rewards.data.model.FrequencyDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.bilvantis.rewards.api.util.FrequencySupport.convertFrequencyDTOToFrequencyEntity;
import static com.bilvantis.rewards.api.util.FrequencySupport.convertFrequencyEntityToFrequencyDTO;

@Service("frequencyServiceImpl")
@Slf4j
public class FrequencyServiceImpl implements FrequencyService<FrequencyDTO, Long> {

    @Autowired
    private FrequencyRepository frequencyRepository;

    @Autowired
    private RewardsProperties rewardsProperties;

    /**
     * Retrieves all frequencies
     *
     * @return List of FrequencyDTO.
     */
    public List<FrequencyDTO> getAllFrequencies() {
        try {
            // Fetch all frequencies
            List<Frequency> frequencies = frequencyRepository.findAll();

            if (CollectionUtils.isNotEmpty(frequencies)) {
                return frequencies.stream()
                        .map(FrequencySupport::convertFrequencyEntityToFrequencyDTO)
                        .collect(Collectors.toList());
            }
            throw new ResourceNotFoundException(rewardsProperties.getFrequenciesNotAvailable());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getFrequenciesNotAvailable(), e);
        }
    }

    /**
     * Retrieves a frequency
     *
     * @param id Id
     * @return The FrequencyDTO
     */
    @Override
    public FrequencyDTO getFrequencyById(Long id) {
        try {
            // Check if the frequency ID is not null
            if (Objects.nonNull(id)) {

                // Fetch frequency by id
                Optional<Frequency> optionalFrequency = frequencyRepository.findById(id);

                // Validate if frequency is present
                if (optionalFrequency.isPresent()) {
                    return convertFrequencyEntityToFrequencyDTO(optionalFrequency.get());
                }

                throw new ResourceNotFoundException(String.format(rewardsProperties.getFrequencyNotAvailableForId(), id));
            }
            throw new ApplicationException(rewardsProperties.getFrequencyIdNotNull());
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getFrequenciesNotAvailable(), e);
        }
    }

    /**
     * Creates a new frequency
     *
     * @param frequencyDTO FrequencyDTO
     * @return The FrequencyDTO
     */
    @Override
    public FrequencyDTO createFrequency(FrequencyDTO frequencyDTO) {
        try {
            // Fetch frequency by name
            Frequency frequencyByName = frequencyRepository.findByName(frequencyDTO.getName());
            if (Objects.nonNull(frequencyByName)) {
                throw new ApplicationException(String.format(rewardsProperties.getFrequencyAlreadyAvailable(), frequencyDTO.getName()));
            }

            // Save frequency
            Frequency savedFrequency = frequencyRepository.save(convertFrequencyDTOToFrequencyEntity(frequencyDTO));

            // Convert FrequencyEntity to FrequencyDTO
            return convertFrequencyEntityToFrequencyDTO(savedFrequency);

        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getFrequencySaveFailed(), e);
        }
    }

    /**
     * Updates an existing frequency
     *
     * @param id           Id
     * @param frequencyDTO FrequencyDTO
     * @return The FrequencyDTO representing the updated frequency.
     */
    @Override
    public FrequencyDTO updateFrequency(Long id, FrequencyDTO frequencyDTO) {
        try {

            // Check if the URL ID and payload ID match
            if (ObjectUtils.notEqual(id, frequencyDTO.getId())) {
                throw new ApplicationException(String.format(rewardsProperties.getFrequencyIdMismatch(), id, frequencyDTO.getId()));
            }

            // Fetch frequency by id
            Optional<Frequency> optionalFrequency = frequencyRepository.findById(id);

            // Validate if frequency is present
            if (optionalFrequency.isPresent()) {
                // Save frequency
                Frequency savedFrequency = frequencyRepository.save(convertFrequencyDTOToFrequencyEntity(frequencyDTO));

                // Convert FrequencyEntity to FrequencyDTO
                return convertFrequencyEntityToFrequencyDTO(savedFrequency);
            }
            throw new ApplicationException(String.format(rewardsProperties.getFrequencyNotAvailableForId(), id));

        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getFrequencySaveFailed(), e);
        }
    }

    /**
     * Soft deletes a frequency by its unique identifier.
     *
     * @param id The unique identifier of the frequency to be soft-deleted..
     */
    @Override
    public void deleteFrequency(Long id) {
        try {
            Optional<Frequency> optionalFrequency = frequencyRepository.findById(id);
            // Check if the frequency data exists in the database
            if (optionalFrequency.isPresent()) {
                Frequency frequency = optionalFrequency.get();
                frequency.setIsActive(false);
                frequencyRepository.save(frequency);
            } else {
                throw new ApplicationException(String.format(rewardsProperties.getFrequenciesNotAvailable(), id));
            }
        } catch (DataAccessException e) {
            log.error(String.format(rewardsProperties.getExceptionErrorMessage(), this.getClass().getSimpleName(),
                    e.getStackTrace()[0].getMethodName()), e);
            throw new ApplicationException(rewardsProperties.getFrequenciesNotAvailable(), e);
        }
    }
}
