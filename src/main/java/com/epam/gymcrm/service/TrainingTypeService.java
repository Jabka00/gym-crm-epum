package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrainingTypeService {

    private final TrainingTypeRepository trainingTypeRepository;
    private final AuthenticationService authenticationService;

    public List<TrainingType> getAllTrainingTypes(Credentials auth) {
        authenticationService.authenticate(auth);
        return trainingTypeRepository.findAll().stream()
                .map(type -> type.getTypeName())
                .toList();
    }
}
