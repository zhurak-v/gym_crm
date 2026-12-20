package com.zhurakv.gym_crm.controllers.training;

import com.zhurakv.gym_crm.controllers.common.dtos.TrainingTypeResponse;
import com.zhurakv.gym_crm.controllers.training.dtos.CreateTrainingRequest;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.zhurakv.gym_crm.controllers.training.dtos.UpdateTrainingRequest;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.training.AddTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.FindTrainingDto;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.models.dtos.training.UpdateTrainingDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ValidationException;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.services.training.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    private TrainingController controller;

    @BeforeEach
    void setUp() {
        this.controller = new TrainingController(this.trainingService);
    }

    @Test
    void createReturnsCreatedTrainingResponse() {
        // Arrange
        final CreateTrainingRequest request = new CreateTrainingRequest(
                "John.Smith", "Jane.Doe", "Morning Yoga", LocalDate.of(2026, 12, 20), 60L
        );
        when(this.trainingService.add(new AddTrainingDto(
                "John.Smith", "Jane.Doe", "Morning Yoga", LocalDate.of(2026, 12, 20), 60L
        ))).thenReturn(training(5L, "Morning Yoga"));

        // Act
        final ResponseEntity<TrainingResponse> response = this.controller.create(request);

        // Assert
        assertEquals(201, response.getStatusCode().value());
        assertEquals(5L, response.getBody().id());
        assertEquals("Morning Yoga", response.getBody().name());
    }

    @Test
    void searchDelegatesToFindByCriteria() {
        // Arrange
        final LocalDate from = LocalDate.of(2026, 1, 1);
        final LocalDate to = LocalDate.of(2026, 12, 31);
        when(this.trainingService.findByCriteria(new FindTrainingDto(1L, 2L, from, to, Specialization.YOGA)))
                .thenReturn(List.of(training(5L, "Morning Yoga")));

        // Act
        final ResponseEntity<List<TrainingResponse>> response = this.controller.search(
                1L, 2L, from, to, Specialization.YOGA
        );

        // Assert
        assertEquals(1, response.getBody().size());
        assertEquals(5L, response.getBody().get(0).id());
    }

    @Test
    void searchRejectsInvalidDateRange() {
        // Act & Assert
        assertThrows(ValidationException.class, () -> this.controller.search(
                1L, null, LocalDate.of(2026, 12, 31), LocalDate.of(2026, 1, 1), null
        ));
        verifyNoInteractions(this.trainingService);
    }

    @Test
    void typesReturnsAllSpecializations() {
        // Act
        final ResponseEntity<List<TrainingTypeResponse>> response = this.controller.types();

        // Assert
        assertEquals(Specialization.values().length, response.getBody().size());
        assertEquals(Specialization.values()[0].name(), response.getBody().get(0).name());
    }

    @Test
    void getUpdateAndDeleteDelegateToService() {
        // Arrange
        when(this.trainingService.findById(5L)).thenReturn(training(5L, "Morning Yoga"));
        when(this.trainingService.update(new UpdateTrainingDto(5L, "Evening Yoga")))
                .thenReturn(training(5L, "Evening Yoga"));

        // Act & Assert
        assertEquals("Morning Yoga", this.controller.get(5L).getBody().name());
        assertEquals("Evening Yoga", this.controller.update(5L, new UpdateTrainingRequest("Evening Yoga")).getBody().name());

        final ResponseEntity<Void> deleted = this.controller.delete(5L);
        assertEquals(200, deleted.getStatusCode().value());
        verify(this.trainingService).delete(new DeleteDto(5L));
    }

    private static TrainingResult training(final Long id, final String name) {
        final Instant start = Instant.parse("2026-12-20T10:00:00Z");
        final TrainerResult trainer = new TrainerResult(
                new EntityResult(1L, start, null, RecordState.ACTIVE),
                new UserResult(
                        new EntityResult(1L, start, null, RecordState.ACTIVE),
                        "Jane", "Doe", "Jane.Doe", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINER), null, null
                ),
                Set.of(Specialization.YOGA),
                Set.of(Audience.WOMEN)
        );
        final TraineeResult trainee = new TraineeResult(
                new EntityResult(2L, start, null, RecordState.ACTIVE),
                new UserResult(
                        new EntityResult(2L, start, null, RecordState.ACTIVE),
                        "John", "Smith", "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE), null, null
                )
        );
        return new TrainingResult(
                new EntityResult(id, start, null, RecordState.ACTIVE),
                trainer,
                trainee,
                name,
                Specialization.YOGA,
                start,
                start.plusSeconds(3600)
        );
    }

}
