package com.zhurakv.gym_crm.controllers.trainer;

import com.zhurakv.gym_crm.controllers.auth.dtos.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.common.AuthSessionHelper;
import com.zhurakv.gym_crm.controllers.common.dtos.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.common.dtos.TraineeSummaryResponse;
import com.zhurakv.gym_crm.controllers.common.dtos.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.controllers.trainer.dtos.TrainerProfileResponse;
import com.zhurakv.gym_crm.controllers.trainer.dtos.TrainerRegistrationRequest;
import com.zhurakv.gym_crm.controllers.trainer.dtos.UpdateTrainerCompetenciesRequest;
import com.zhurakv.gym_crm.controllers.trainer.dtos.UpdateTrainerRequest;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.CredentialsResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.FindFreeTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.FindTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.trainer.UpdateTrainerDto;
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
class TrainerControllerTest {

    @Mock
    private AuthService authService;
    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;
    @Mock
    private TrainingService trainingService;

    private TrainerController controller;

    @BeforeEach
    void setUp() {
        final AuthSessionHelper helper = new AuthSessionHelper(this.authService, new RefreshTokenCookie("P7D", false));
        this.controller = new TrainerController(
                helper, this.traineeService, this.trainerService, this.trainingService
        );
    }

    @Test
    void registerCreatesTrainerLogsInAndSetsRefreshCookie() {
        // Arrange
        final TrainerRegistrationRequest request = new TrainerRegistrationRequest(
                "Jane", "Doe", Specialization.YOGA, Set.of(Audience.WOMEN)
        );
        when(this.authService.register(request.toDto())).thenReturn(new CredentialsResult("Jane.Doe", "pass123456"));
        when(this.authService.login(new LoginDto("Jane.Doe", "pass123456")))
                .thenReturn(new AuthResult("access", "refresh"));

        // Act
        final ResponseEntity<RegistrationResponse> response = this.controller.register(request);

        // Assert
        assertEquals(201, response.getStatusCode().value());
        assertEquals("Jane.Doe", response.getBody().username());
        assertTrue(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE).contains("refreshToken=refresh"));
    }

    @Test
    void searchDefaultsNullSetsAndReturnsTrainers() {
        // Arrange
        final TrainerResult trainer = trainer(20L, "Jane.Doe");
        when(this.trainerService.findBySpecializationsAndAudiences(new FindTrainersDto(Set.of(), Set.of())))
                .thenReturn(List.of(trainer));

        // Act
        final ResponseEntity<List<TrainerSummaryResponse>> response = this.controller.search(null, null);

        // Assert
        assertEquals(1, response.getBody().size());
        assertEquals(20L, response.getBody().get(0).id());
        assertEquals(Set.of(Audience.WOMEN), response.getBody().get(0).audiences());
    }

    @Test
    void findFreeRejectsInvalidInstantRange() {
        // Arrange
        final Instant start = Instant.parse("2026-12-20T12:00:00Z");
        final Instant end = Instant.parse("2026-12-20T11:00:00Z");

        // Act & Assert
        assertThrows(ValidationException.class, () -> this.controller.findFree(
                Specialization.YOGA, Audience.WOMEN, start, end
        ));
        verifyNoInteractions(this.trainerService);
    }

    @Test
    void findFreeReturnsAvailableTrainers() {
        // Arrange
        final Instant start = Instant.parse("2026-12-20T10:00:00Z");
        final Instant end = Instant.parse("2026-12-20T11:00:00Z");
        final TrainerResult trainer = trainer(20L, "Jane.Doe");
        when(this.trainerService.findFreeTrainers(
                new FindFreeTrainersDto(Specialization.YOGA, Audience.WOMEN, start, end)
        )).thenReturn(List.of(trainer));

        // Act
        final ResponseEntity<List<TrainerSummaryResponse>> response = this.controller.findFree(
                Specialization.YOGA, Audience.WOMEN, start, end
        );

        // Assert
        assertEquals(1, response.getBody().size());
        assertEquals("Jane.Doe", response.getBody().get(0).username());
    }

    @Test
    void getAndTraineesAndTrainingsReturnExpectedData() {
        // Arrange
        final TrainerResult trainer = trainer(20L, "Jane.Doe");
        final TraineeResult trainee = trainee(10L, "John.Smith");
        when(this.trainerService.findByUsername(new FindUsersDto("Jane.Doe"))).thenReturn(trainer);
        when(this.traineeService.findByTrainerUsername(new FindUsersDto("Jane.Doe"))).thenReturn(List.of(trainee));
        when(this.trainingService.findByTrainer(new FindUserTrainingsDto(
                "Jane.Doe", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), "John", null
        ))).thenReturn(List.of(training(30L, trainer, trainee)));

        // Act
        final TrainerProfileResponse profile = this.controller.get("Jane.Doe").getBody();
        final List<TraineeSummaryResponse> trainees = this.controller.trainees("Jane.Doe").getBody();
        final List<TrainingResponse> trainings = this.controller.trainings(
                "Jane.Doe", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), "John"
        ).getBody();

        // Assert
        assertEquals(20L, profile.id());
        assertEquals(1, profile.trainees().size());
        assertEquals(1, trainees.size());
        assertEquals(10L, trainees.get(0).id());
        assertEquals(1, trainings.size());
        assertEquals(30L, trainings.get(0).id());
    }

    @Test
    void updateProfileUpdateCompetenciesChangeActivityAndDeleteDelegateToService() {
        // Arrange
        final TrainerResult trainer = trainer(20L, "Jane.Doe");
        final UpdateTrainerRequest profileRequest = new UpdateTrainerRequest("Jane.Doe", "Jane", "Doe", true);
        final UpdateTrainerCompetenciesRequest compRequest = new UpdateTrainerCompetenciesRequest(
                Set.of(Specialization.BOXING), Set.of(Audience.MEN)
        );
        when(this.trainerService.updateProfile(profileRequest.toDto())).thenReturn(trainer);
        when(this.trainerService.update(new UpdateTrainerDto(20L, Set.of(Specialization.BOXING), Set.of(Audience.MEN))))
                .thenReturn(trainer);
        when(this.traineeService.findByTrainerUsername(new FindUsersDto("Jane.Doe"))).thenReturn(List.of());

        // Act & Assert
        assertEquals(20L, this.controller.updateProfile(profileRequest).getBody().id());
        assertEquals(20L, this.controller.update(20L, compRequest).getBody().id());

        this.controller.changeActivity(new ChangeActivityRequest("Jane.Doe", false));
        verify(this.trainerService).changeStatus(new ChangeActivityDto("Jane.Doe", false));

        this.controller.delete(20L);
        verify(this.trainerService).delete(new DeleteDto(20L));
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
