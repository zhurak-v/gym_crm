package com.zhurakv.gym_crm.controllers.trainer;

import com.zhurakv.gym_crm.controllers.auth.dtos.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.common.AuthSessionHelper;
import com.zhurakv.gym_crm.controllers.common.ValidationSupport;
import com.zhurakv.gym_crm.controllers.common.dtos.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.common.dtos.TraineeSummaryResponse;
import com.zhurakv.gym_crm.controllers.common.dtos.TrainerSummaryResponse;
import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.trainer.dtos.TrainerProfileResponse;
import com.zhurakv.gym_crm.controllers.trainer.dtos.TrainerRegistrationRequest;
import com.zhurakv.gym_crm.controllers.trainer.dtos.UpdateTrainerCompetenciesRequest;
import com.zhurakv.gym_crm.controllers.trainer.dtos.UpdateTrainerRequest;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainer.FindFreeTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.FindTrainersDto;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.training.FindUserTrainingsDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.entities.trainer.Audience;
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

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/trainers")
@Tag(name = "Trainers", description = "Trainer registration, search, profile, trainees and trainings")
public class TrainerController {

    private final AuthSessionHelper authSessionHelper;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public TrainerController(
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
            summary = "Trainer registration",
            description = "Public endpoint. Generates username and password.",
            security = {},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Trainer registered"),
                    @ApiResponse(responseCode = "400", description = "Validation error")
            }
    )
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody final TrainerRegistrationRequest request) {
        return this.authSessionHelper.registerTrainer(request.toDto());
    }

    @GetMapping
    @Authorize
    @Operation(
            summary = "Search trainers by specializations and audiences",
            description = "Returns trainers matching the given specializations and audiences (or all when omitted).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Matching trainers returned"),
                    @ApiResponse(responseCode = "401", description = "Missing or invalid access token")
            }
    )
    public ResponseEntity<List<TrainerSummaryResponse>> search(
            @RequestParam(value = "specializations", required = false) final Set<Specialization> specializations,
            @RequestParam(value = "audiences", required = false) final Set<Audience> audiences
    ) {
        final FindTrainersDto criteria = new FindTrainersDto(
                specializations == null ? Set.of() : specializations,
                audiences == null ? Set.of() : audiences
        );
        return ResponseEntity.ok(
                this.trainerService.findBySpecializationsAndAudiences(criteria).stream()
                        .map(TrainerSummaryResponse::of)
                        .toList()
        );
    }

    @GetMapping("/free")
    @Authorize
    @Operation(
            summary = "Find free trainers for a time slot",
            description = "Returns trainers matching the specialization and audience who have no overlapping trainings.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Available trainers returned"),
                    @ApiResponse(responseCode = "400", description = "Invalid parameters or time range"),
                    @ApiResponse(responseCode = "401", description = "Missing or invalid access token")
            }
    )
    public ResponseEntity<List<TrainerSummaryResponse>> findFree(
            @RequestParam("type") final Specialization type,
            @RequestParam("audience") final Audience audience,
            @RequestParam("startedAt") final Instant startedAt,
            @RequestParam("finishedAt") final Instant finishedAt
    ) {
        ValidationSupport.requireValidInstantRange(startedAt, finishedAt, "startedAt", "finishedAt");
        return ResponseEntity.ok(
                this.trainerService.findFreeTrainers(
                        new FindFreeTrainersDto(type, audience, startedAt, finishedAt)
                ).stream().map(TrainerSummaryResponse::of).toList()
        );
    }

    @GetMapping("/{username}")
    @Authorize
    @Operation(
            summary = "Get trainer profile",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile found"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    public ResponseEntity<TrainerProfileResponse> get(@PathVariable("username") final String username) {
        return ResponseEntity.ok(this.profile(this.trainerService.findByUsername(new FindUsersDto(username))));
    }

    @GetMapping("/{username}/trainees")
    @Authorize
    @Operation(
            summary = "Get trainees trained by the trainer",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainees list"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    public ResponseEntity<List<TraineeSummaryResponse>> trainees(@PathVariable("username") final String username) {
        return ResponseEntity.ok(
                this.traineeService.findByTrainerUsername(new FindUsersDto(username)).stream()
                        .map(TraineeSummaryResponse::of)
                        .toList()
        );
    }

    @GetMapping("/{username}/trainings")
    @Authorize
    @Operation(
            summary = "Get trainer trainings list",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainings list"),
                    @ApiResponse(responseCode = "400", description = "Invalid date range"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    public ResponseEntity<List<TrainingResponse>> trainings(
            @PathVariable("username") final String username,
            @RequestParam(value = "periodFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodTo,
            @RequestParam(value = "traineeName", required = false) final String traineeName
    ) {
        ValidationSupport.requireValidDateRange(periodFrom, periodTo, "periodFrom", "periodTo");
        return ResponseEntity.ok(
                this.trainingService.findByTrainer(
                        new FindUserTrainingsDto(username, periodFrom, periodTo, traineeName, null)
                ).stream().map(TrainingResponse::ofTrainer).toList()
        );
    }

    @PutMapping
    @Authorize(roles = User.Role.TRAINER)
    @Operation(
            summary = "Update trainer profile",
            description = "Updates name and activity status by username; specialization is read only here.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile updated"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    public ResponseEntity<TrainerProfileResponse> updateProfile(@Valid @RequestBody final UpdateTrainerRequest request) {
        return ResponseEntity.ok(this.profile(this.trainerService.updateProfile(request.toDto())));
    }

    @PutMapping("/{id}")
    @Authorize(roles = User.Role.TRAINER)
    @Operation(
            summary = "Update trainer specializations and audiences",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainer competencies updated"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    public ResponseEntity<TrainerProfileResponse> update(
            @PathVariable("id") final Long id,
            @Valid @RequestBody final UpdateTrainerCompetenciesRequest request
    ) {
        return ResponseEntity.ok(this.profile(this.trainerService.update(request.toDto(id))));
    }

    @PatchMapping("/active")
    @Authorize(roles = User.Role.TRAINER)
    @Operation(
            summary = "Activate/De-activate trainer",
            description = "Not idempotent: repeating the same status returns 409",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Status changed"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found"),
                    @ApiResponse(responseCode = "409", description = "Status is already set")
            }
    )
    public ResponseEntity<Void> changeActivity(@Valid @RequestBody final ChangeActivityRequest request) {
        this.trainerService.changeStatus(request.toDto());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @Authorize(roles = User.Role.TRAINER)
    @Operation(
            summary = "Delete trainer by id",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Trainer deleted"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    public ResponseEntity<Void> delete(@PathVariable("id") final Long id) {
        this.trainerService.delete(new DeleteDto(id));
        return ResponseEntity.ok().build();
    }

    private TrainerProfileResponse profile(final TrainerResult trainer) {
        return TrainerProfileResponse.of(
                trainer,
                this.traineeService.findByTrainerUsername(new FindUsersDto(trainer.userResult().username()))
        );
    }

}
