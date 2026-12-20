package com.zhurakv.gym_crm.controllers.trainee;

import com.zhurakv.gym_crm.controllers.auth.dtos.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.common.AuthSessionHelper;
import com.zhurakv.gym_crm.controllers.common.ValidationSupport;
import com.zhurakv.gym_crm.controllers.common.dtos.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.common.dtos.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TraineeProfileResponse;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TraineeRegistrationRequest;
import com.zhurakv.gym_crm.controllers.trainee.dtos.TrainerTrainedResponse;
import com.zhurakv.gym_crm.controllers.trainee.dtos.UpdateTraineeRequest;
import com.zhurakv.gym_crm.controllers.trainee.dtos.UpdateTraineeTrainersRequest;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.TraineeResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.training.FindUserTrainingsDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.training.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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
@Tag(name = "Trainees", description = "Trainee registration, profile, trainers and training history")
public class TraineeController {

    private final AuthSessionHelper authSessionHelper;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public TraineeController(
            final AuthSessionHelper authSessionHelper,
            final TraineeService traineeService,
            final TrainerService trainerService,
            final TrainingService trainingService
    ) {
        this.authSessionHelper = authSessionHelper;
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
        return this.authSessionHelper.registerTrainee(request.toDto());
    }

    @GetMapping("/{username}")
    @Authorize
    @Operation(
            summary = "Get trainee profile",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile found"),
                    @ApiResponse(responseCode = "401", description = "Invalid credentials"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    public ResponseEntity<TraineeProfileResponse> get(@PathVariable("username") final String username) {
        return ResponseEntity.ok(this.profile(this.traineeService.findByUsername(new FindUsersDto(username))));
    }

    @GetMapping("/{username}/trainers")
    @Authorize
    @Operation(
            summary = "Get trainers the trainee trained with and the ones not yet assigned, with training info"
    )
    public ResponseEntity<TrainerTrainedResponse> trainers(@PathVariable("username") final String username) {
        return ResponseEntity.ok(TrainerTrainedResponse.of(
                this.trainerService.findTraineeTrainers(new FindUsersDto(username))
        ));
    }

    @GetMapping("/{username}/trainers/available")
    @Authorize
    @Operation(
            summary = "Get active trainers not assigned to the trainee",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainers list"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    public ResponseEntity<List<TrainerSummaryResponse>> availableTrainers(
            @PathVariable("username") final String username
    ) {
        return ResponseEntity.ok(
                this.trainerService.findTraineeTrainers(new FindUsersDto(username)).notTrained().stream()
                        .map(TrainerSummaryResponse::of)
                        .toList()
        );
    }

    @GetMapping("/{username}/trainings")
    @Authorize
    @Operation(
            summary = "Get trainee trainings list",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainings list"),
                    @ApiResponse(responseCode = "400", description = "Invalid date range"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    public ResponseEntity<List<TrainingResponse>> trainings(
            @PathVariable("username") final String username,
            @RequestParam(value = "periodFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodTo,
            @RequestParam(value = "trainerName", required = false) final String trainerName,
            @RequestParam(value = "trainingType", required = false) final Specialization trainingType
    ) {
        ValidationSupport.requireValidDateRange(periodFrom, periodTo, "periodFrom", "periodTo");
        return ResponseEntity.ok(
                this.trainingService.findByTrainee(
                        new FindUserTrainingsDto(username, periodFrom, periodTo, trainerName, trainingType)
                ).stream().map(TrainingResponse::ofTrainee).toList()
        );
    }

    @PutMapping
    @Authorize(roles = User.Role.TRAINEE)
    @Operation(
            summary = "Update trainee profile",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile updated"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    public ResponseEntity<TraineeProfileResponse> update(@Valid @RequestBody final UpdateTraineeRequest request) {
        return ResponseEntity.ok(this.profile(this.traineeService.update(request.toDto())));
    }

    @PutMapping("/trainers")
    @Authorize(roles = User.Role.TRAINEE)
    @Operation(
            summary = "Update trainee's trainer list",
            description = "Validates the trainee and trainers and returns the resolved trainers list",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainers list"),
                    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
            }
    )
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

    @PatchMapping("/active")
    @Authorize(roles = User.Role.TRAINEE)
    @Operation(
            summary = "Activate/De-activate trainee",
            description = "Not idempotent: repeating the same status returns 409",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Status changed"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found"),
                    @ApiResponse(responseCode = "409", description = "Status is already set")
            }
    )
    public ResponseEntity<Void> changeActivity(@Valid @RequestBody final ChangeActivityRequest request) {
        this.traineeService.changeStatus(request.toDto());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{username}")
    @Authorize(roles = User.Role.TRAINEE)
    @Operation(
            summary = "Delete trainee profile by username",
            description = "Hard delete with cascade deletion of the trainee's trainings",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainee deleted"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    public ResponseEntity<Void> delete(@PathVariable("username") final String username) {
        this.traineeService.deleteByUsername(new FindUsersDto(username));
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/id/{id}")
    @Authorize(roles = User.Role.TRAINEE)
    @Operation(
            summary = "Delete trainee by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainee deleted"),
                    @ApiResponse(responseCode = "404", description = "Trainee not found")
            }
    )
    public ResponseEntity<Void> deleteById(@PathVariable("id") final Long id) {
        this.traineeService.delete(new DeleteDto(id));
        return ResponseEntity.ok().build();
    }

    private TraineeProfileResponse profile(final TraineeResult trainee) {
        final List<TrainerResult> trainers = this.trainerService.findByTraineeUsername(
                new FindUsersDto(trainee.userResult().username())
        );
        return TraineeProfileResponse.of(trainee, trainers);
    }

}
