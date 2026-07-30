package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.response.TrainingTypeResponse;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TrainingTypeService {

    private final TrainingTypeRepository trainingTypeRepository;
    private final AuthenticationService authenticationService;

    public List<TrainingTypeResponse> getAllTrainingTypes(Credentials auth) {
        authenticationService.authenticate(auth);
        return trainingTypeRepository.findAll().stream()
                .map(type -> new TrainingTypeResponse(type.getId(), type.getTypeName().name()))
                .toList();
    }
}
