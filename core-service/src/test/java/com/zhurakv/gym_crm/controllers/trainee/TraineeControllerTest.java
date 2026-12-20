package com.zhurakv.gym_crm.controllers.trainee;

import com.zhurakv.gym_crm.controllers.auth.dtos.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.common.AuthSessionHelper;
import com.zhurakv.gym_crm.controllers.common.dtos.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.common.dtos.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TraineeProfileResponse;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TraineeRegistrationRequest;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TrainerTrainedResponse;
import com.zhurakv.gym_crm.controllers.trainee.dtos.UpdateTraineeRequest;
import com.zhurakv.gym_crm.controllers.trainee.dtos.UpdateTraineeTrainersRequest;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.CredentialsResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterDto;
import com.zhurakv.gym_crm.models.dtos.auth.RegisterTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TraineeTrainersResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerTrainingsResult;
import com.zhurakv.gym_crm.models.dtos.training.FindUserTrainingsDto;
import com.zhurakv.gym_crm.models.dtos.training.TrainingResult;
import com.zhurakv.gym_crm.models.dtos.user.ChangeActivityDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ValidationException;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.services.auth.AuthService;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.training.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    @Mock
    private AuthService authService;
    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;

    private TraineeController controller;

    @BeforeEach
    void setUp() {
        final AuthSessionHelper helper = new AuthSessionHelper(this.authService, new RefreshTokenCookie("P7D", false));
        this.controller = new TraineeController(
                helper, this.traineeService, this.trainerService, this.trainingService
        );
    }

    @Test
    void registerCreatesTraineeLogsInAndSetsRefreshCookie() {
        // Arrange
        final TraineeRegistrationRequest request = new TraineeRegistrationRequest(
                "John", "Smith", LocalDate.of(1995, 4, 12), "Kyiv"
        );
        final RegisterTraineeDto dto = new RegisterTraineeDto(
                new RegisterDto("John", "Smith", LocalDate.of(1995, 4, 12), "Kyiv")
        );
        when(this.authService.register(dto)).thenReturn(new CredentialsResult("John.Smith", "pass123456"));
        when(this.authService.login(new LoginDto("John.Smith", "pass123456")))
                .thenReturn(new AuthResult("access", "refresh"));

        // Act
        final ResponseEntity<RegistrationResponse> response = this.controller.register(request);

        // Assert
        assertEquals(201, response.getStatusCode().value());
        assertEquals(new RegistrationResponse("John.Smith", "pass123456", "access"), response.getBody());
        assertTrue(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE).contains("refreshToken=refresh"));
    }

    @Test
    void getReturnsTraineeProfileWithAssignedTrainers() {
        // Arrange
        final TraineeResult trainee = trainee(10L, "John.Smith");
        final TrainerResult trainer = trainer(20L, "Jane.Doe");
        when(this.traineeService.findByUsername(new FindUsersDto("John.Smith"))).thenReturn(trainee);
        when(this.trainerService.findByTraineeUsername(new FindUsersDto("John.Smith"))).thenReturn(List.of(trainer));

        // Act
        final ResponseEntity<TraineeProfileResponse> response = this.controller.get("John.Smith");

        // Assert
        assertEquals(10L, response.getBody().id());
        assertEquals("John.Smith", response.getBody().username());
        assertEquals(1, response.getBody().trainers().size());
        assertEquals(20L, response.getBody().trainers().get(0).id());
    }

    @Test
    void trainersAndAvailableTrainersDelegateToTrainerService() {
        // Arrange
        final TraineeResult trainee = trainee(10L, "John.Smith");
        final TrainerResult trainedTrainer = trainer(20L, "Jane.Doe");
        final TrainerResult freeTrainer = trainer(21L, "Bob.Coach");
        final TrainingResult training = training(30L, trainedTrainer, trainee);
        when(this.trainerService.findTraineeTrainers(new FindUsersDto("John.Smith")))
                .thenReturn(new TraineeTrainersResult(
                        List.of(new TrainerTrainingsResult(trainedTrainer, List.of(training))),
                        List.of(freeTrainer)
                ));

        // Act
        final ResponseEntity<TrainerTrainedResponse> all = this.controller.trainers("John.Smith");
        final ResponseEntity<List<TrainerSummaryResponse>> available = this.controller.availableTrainers("John.Smith");

        // Assert
        assertEquals(1, all.getBody().trained().size());
        assertEquals(1, all.getBody().notTrained().size());
        assertEquals(1, available.getBody().size());
        assertEquals("Bob.Coach", available.getBody().get(0).username());
    }

    @Test
    void trainingsRejectsInvalidDateRange() {
        // Act & Assert
        assertThrows(ValidationException.class, () -> this.controller.trainings(
                "John.Smith",
                LocalDate.of(2026, 12, 31),
                LocalDate.of(2026, 1, 1),
                null,
                null
        ));
        verifyNoInteractions(this.trainingService);
    }

    @Test
    void trainingsReturnsFilteredTrainings() {
        // Arrange
        final TraineeResult trainee = trainee(10L, "John.Smith");
        final TrainerResult trainer = trainer(20L, "Jane.Doe");
        when(this.trainingService.findByTrainee(new FindUserTrainingsDto(
                "John.Smith", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), "Jane", Specialization.YOGA
        ))).thenReturn(List.of(training(30L, trainer, trainee)));

        // Act
        final ResponseEntity<List<TrainingResponse>> response = this.controller.trainings(
                "John.Smith",
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31),
                "Jane",
                Specialization.YOGA
        );

        // Assert
        assertEquals(1, response.getBody().size());
        assertEquals(30L, response.getBody().get(0).id());
    }

    @Test
    void updateUpdateTrainersChangeActivityAndDeletesDelegateToServices() {
        // Arrange
        final TraineeResult trainee = trainee(10L, "John.Smith");
        final TrainerResult trainer = trainer(20L, "Jane.Doe");
        final UpdateTraineeRequest updateRequest = new UpdateTraineeRequest(
                "John.Smith", "John", "Smith", LocalDate.of(1995, 4, 12), "Kyiv", true
        );
        when(this.traineeService.update(updateRequest.toDto())).thenReturn(trainee);
        when(this.trainerService.findByTraineeUsername(new FindUsersDto("John.Smith"))).thenReturn(List.of(trainer));
        when(this.traineeService.findByUsername(new FindUsersDto("John.Smith"))).thenReturn(trainee);
        when(this.trainerService.findByUsernames(Set.of("Jane.Doe"))).thenReturn(List.of(trainer));

        // Act & Assert
        assertEquals(10L, this.controller.update(updateRequest).getBody().id());

        final List<TrainerSummaryResponse> updatedTrainers = this.controller.updateTrainers(
                new UpdateTraineeTrainersRequest(
                        "John.Smith",
                        List.of(new UpdateTraineeTrainersRequest.TrainerUsername("Jane.Doe"))
                )
        ).getBody();
        assertEquals(1, updatedTrainers.size());

        this.controller.changeActivity(new ChangeActivityRequest("John.Smith", false));
        verify(this.traineeService).changeStatus(new ChangeActivityDto("John.Smith", false));

        this.controller.delete("John.Smith");
        verify(this.traineeService).deleteByUsername(new FindUsersDto("John.Smith"));

        this.controller.deleteById(10L);
        verify(this.traineeService).delete(new DeleteDto(10L));
    }

    private static TraineeResult trainee(final Long id, final String username) {
        return new TraineeResult(
                new EntityResult(id, Instant.now(), null, RecordState.ACTIVE),
                new UserResult(
                        new EntityResult(id, Instant.now(), null, RecordState.ACTIVE),
                        "John", "Smith", username, User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE), null, null
                )
        );
    }

    private static TrainerResult trainer(final Long id, final String username) {
        return new TrainerResult(
                new EntityResult(id, Instant.now(), null, RecordState.ACTIVE),
                new UserResult(
                        new EntityResult(id, Instant.now(), null, RecordState.ACTIVE),
                        "Jane", "Doe", username, User.UserStatus.ACTIVE, Set.of(User.Role.TRAINER), null, null
                ),
                Set.of(Specialization.YOGA),
                Set.of(Audience.WOMEN)
        );
    }

    private static TrainingResult training(final Long id, final TrainerResult trainer, final TraineeResult trainee) {
        final Instant start = Instant.parse("2026-12-20T10:00:00Z");
        return new TrainingResult(
                new EntityResult(id, start, null, RecordState.ACTIVE),
                trainer,
                trainee,
                "Morning Yoga",
                Specialization.YOGA,
                start,
                start.plusSeconds(3600)
        );
    }

}
