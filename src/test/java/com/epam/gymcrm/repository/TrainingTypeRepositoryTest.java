package com.epam.gymcrm.repository;

import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.support.RepositoryDataJpaTest;
import com.epam.gymcrm.support.RepositoryFixtures;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryDataJpaTest
class TrainingTypeRepositoryTest {

    @Autowired
    private TrainingTypeRepository trainingTypeRepository;

    @Autowired
    private SessionFactory sessionFactory;

    @BeforeEach
    void setUp() {
        for (TrainingType type : TrainingType.values()) {
            RepositoryFixtures.persistType(sessionFactory, type);
        }
    }

    @ParameterizedTest
    @EnumSource(TrainingType.class)
    void shouldFindTrainingTypesByName(TrainingType type) {
        assertThat(trainingTypeRepository.findByTypeName(type))
                .isPresent()
                .get()
                .extracting(TrainingTypeEntity::getTypeName)
                .isEqualTo(type);
    }

    @Test
    void shouldFindCrossfit() {
        assertThat(trainingTypeRepository.findByTypeName(TrainingType.CROSSFIT))
                .get()
                .extracting(TrainingTypeEntity::getTypeName)
                .isEqualTo(TrainingType.CROSSFIT);
    }

    @Test
    void shouldReturnEmptyWhenTypeNameIsNull() {
        assertThat(trainingTypeRepository.findByTypeName(null)).isEmpty();
    }

    @Test
    void shouldFindAllTrainingTypes() {
        assertThat(trainingTypeRepository.findAll())
                .extracting(TrainingTypeEntity::getTypeName)
                .containsExactlyInAnyOrder(TrainingType.values());
    }
}
