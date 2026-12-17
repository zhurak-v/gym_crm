package com.zhurakv.gym_crm.controllers.trainee;

import com.zhurakv.gym_crm.controllers.auth.dtos.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.exceptions.ValidationException;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.controllers.common.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.trainee.dtos.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TraineeProfileResponse;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TraineeRegistrationRequest;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TrainerTrainedResponse;
import com.zhurakv.gym_crm.controllers.trainee.dtos.UpdateTraineeRequest;
import com.zhurakv.gym_crm.controllers.trainee.dtos.UpdateTraineeTrainersRequest;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.auth.CredentialsResult;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.training.FindUserTrainingsDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.services.auth.AuthService;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/trainees")
@Tag(name = "Trainees", description = "Trainee profile management")
public class TraineeController {

    private final AuthService authService;
    private final RefreshTokenCookie refreshCookie;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public TraineeController(
            final AuthService authService,
            final RefreshTokenCookie refreshCookie,
            final TraineeService traineeService,
            final TrainerService trainerService,
            final TrainingService trainingService
    ) {
        this.authService = authService;
        this.refreshCookie = refreshCookie;
        this.traineeService = traineeService;
        this.trainerService = trainerService;
        this.trainingService = trainingService;
    }

    @PostMapping("/register")
    @Operation(
            summary = "Trainee registration",
            description = "Public endpoint. Generates username and password.",
            security = {},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Trainee registered"),
                    @ApiResponse(responseCode = "400", description = "Validation error")
            }
    )
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody final TraineeRegistrationRequest request) {
        final CredentialsResult credentials = this.authService.register(request.toDto());
        final AuthResult tokens = this.authService.login(
                new LoginDto(credentials.username(), credentials.password())
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, this.refreshCookie.issue(tokens.refreshToken()))
                .body(new RegistrationResponse(
                        credentials.username(), credentials.password(), tokens.accessToken()
                ));
    }

    @GetMapping("/{username}")
    @Operation(
            summary = "Get trainee profile",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile found"),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    @Authorize
    public ResponseEntity<TraineeProfileResponse> get(@PathVariable("username") final String username) {
        return ResponseEntity.ok(profile(this.traineeService.findByUsername(new FindUsersDto(username))));
    }

    @PutMapping
    @Operation(
            summary = "Update trainee profile",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile updated"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    @Authorize(roles = User.Role.TRAINEE)
    public ResponseEntity<TraineeProfileResponse> update(@Valid @RequestBody final UpdateTraineeRequest request) {
        return ResponseEntity.ok(profile(this.traineeService.update(request.toDto())));
    }

    @DeleteMapping("/{username}")
    @Operation(
            summary = "Delete trainee profile",
            description = "Hard delete with cascade deletion of the trainee's trainings",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainee deleted"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    @Authorize(roles = User.Role.TRAINEE)
    public ResponseEntity<Void> delete(@PathVariable("username") final String username) {
        this.traineeService.deleteByUsername(new FindUsersDto(username));
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/active")
    @Operation(
            summary = "Activate/De-activate trainee",
            description = "Not idempotent: repeating the same status returns 409",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Status changed"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found"),
                    @ApiResponse(responseCode = "409", description = "Status is already set")
            }
    )
    @Authorize(roles = User.Role.TRAINEE)
    public ResponseEntity<Void> changeActivity(@Valid @RequestBody final ChangeActivityRequest request) {
        this.traineeService.changeStatus(request.toDto());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainers")
    @Operation(
            summary = "Get trainers the trainee trained with and the ones not yet assigned, with training info"
    )
    @Authorize
    public ResponseEntity<TrainerTrainedResponse> trainers(@PathVariable("username") final String username) {
        return ResponseEntity.ok(TrainerTrainedResponse.of(this.trainerService.findTraineeTrainers(new FindUsersDto(username))));
    }

    @GetMapping("/{username}/trainers/available")
    @Operation(
            summary = "Get active trainers not assigned to the trainee",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainers list"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    @Authorize
    public ResponseEntity<List<TrainerSummaryResponse>> availableTrainers(@PathVariable("username") final String username) {
        return ResponseEntity.ok(this.trainerService.findTraineeTrainers(new FindUsersDto(username)).notTrained().stream()
                .map(TrainerSummaryResponse::of)
                .toList());
    }

    @PutMapping("/trainers")
    @Operation(
            summary = "Update trainee's trainer list",
            description = "Validates the trainee and trainers and returns the resolved trainers list",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainers list"),
                    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
            }
    )
    @Authorize(roles = User.Role.TRAINEE)
    public ResponseEntity<List<TrainerSummaryResponse>> updateTrainers(
            @Valid @RequestBody final UpdateTraineeTrainersRequest request
    ) {
        this.traineeService.findByUsername(new FindUsersDto(request.traineeUsername()));
        final Set<String> usernames = request.trainers().stream()
                .map(UpdateTraineeTrainersRequest.TrainerUsername::username)
                .collect(Collectors.toSet());
        return ResponseEntity.ok(this.trainerService.findByUsernames(usernames).stream()
                .map(TrainerSummaryResponse::of)
                .toList());
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get trainee trainings list")
    @Authorize
    public ResponseEntity<List<TrainingResponse>> trainings(
            @PathVariable("username") final String username,
            @RequestParam(value = "periodFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodTo,
            @RequestParam(value = "trainerName", required = false) final String trainerName,
            @RequestParam(value = "trainingType", required = false) final Specialization trainingType
    ) {
        if (periodFrom != null && periodTo != null && periodFrom.isAfter(periodTo)) {
            throw new ValidationException("periodFrom", "must not be after periodTo");
        }
        return ResponseEntity.ok(this.trainingService.findByTrainee(
                new FindUserTrainingsDto(username, periodFrom, periodTo, trainerName, trainingType)
        ).stream().map(TrainingResponse::ofTrainee).toList());
    }

    private TraineeProfileResponse profile(final TraineeResult trainee) {
        final List<TrainerResult> trainers = this.trainerService.findByTraineeUsername(
                new FindUsersDto(trainee.userResult().username())
        );
        return TraineeProfileResponse.of(trainee, trainers);
    }

}
