package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.response.TrainingTypeResponse;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import com.epam.gymcrm.support.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingTypeServiceTest {

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private TrainingTypeService trainingTypeService;

    @Test
    void shouldReturnAllTrainingTypesAfterAuthentication() {
        Credentials auth = TestDataFactory.aliceCredentials();
        TrainingTypeEntity yoga = TestDataFactory.yogaTypeEntity();
        TrainingTypeEntity boxing = TestDataFactory.boxingTypeEntity();
        doNothing().when(authenticationService).authenticate(auth);
        when(trainingTypeRepository.findAll()).thenReturn(List.of(yoga, boxing));

        List<TrainingTypeResponse> actual = trainingTypeService.getAllTrainingTypes(auth);

        assertThat(actual).containsExactly(
                new TrainingTypeResponse(1L, TrainingType.YOGA.name()),
                new TrainingTypeResponse(3L, TrainingType.BOXING.name())
        );
        verify(authenticationService).authenticate(auth);
    }

    @Test
    void shouldFailWhenCredentialsInvalid() {
        Credentials auth = new Credentials("Alice.Walker", "wrong");
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticate(auth);

        assertThatThrownBy(() -> trainingTypeService.getAllTrainingTypes(auth))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
