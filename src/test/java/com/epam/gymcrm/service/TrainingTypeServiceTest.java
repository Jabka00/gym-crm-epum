package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.exception.AuthenticationException;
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
        doNothing().when(authenticationService).authenticate(auth);
        when(trainingTypeRepository.findAll()).thenReturn(List.of(
                TestDataFactory.yogaTypeEntity(),
                TestDataFactory.boxingTypeEntity()
        ));

        List<TrainingType> actual = trainingTypeService.getAllTrainingTypes(auth);

        assertThat(actual).containsExactly(TrainingType.YOGA, TrainingType.BOXING);
        verify(authenticationService).authenticate(auth);
    }

    @Test
    void shouldFailWhenCredentialsInvalid() {
        Credentials auth = new Credentials("Alice.Walker", "wrong");
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticate(auth);

        assertThatThrownBy(() -> trainingTypeService.getAllTrainingTypes(auth))
                .isInstanceOf(AuthenticationException.class);
    }
}
