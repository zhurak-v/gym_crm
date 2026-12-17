package com.zhurakv.gym_crm.controllers.trainer;

import com.zhurakv.gym_crm.controllers.auth.dtos.RegistrationResponse;
import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.security.RefreshTokenCookie;
import com.zhurakv.gym_crm.models.exceptions.ValidationException;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.controllers.trainee.dtos.ChangeActivityRequest;
import com.zhurakv.gym_crm.controllers.trainer.dtos.TrainerProfileResponse;
import com.zhurakv.gym_crm.controllers.trainer.dtos.TrainerRegistrationRequest;
import com.zhurakv.gym_crm.controllers.trainer.dtos.UpdateTrainerRequest;
import com.zhurakv.gym_crm.controllers.training.dtos.TrainingResponse;
import com.zhurakv.gym_crm.models.dtos.auth.CredentialsResult;
import com.zhurakv.gym_crm.models.dtos.trainer.TrainerResult;
import com.zhurakv.gym_crm.models.dtos.training.FindUserTrainingsDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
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

@RestController
@RequestMapping("/trainers")
@Tag(name = "Trainers", description = "Trainer profile management")
public class TrainerController {

    private final AuthService authService;
    private final RefreshTokenCookie refreshCookie;
    private final TraineeService traineeService;
    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @Autowired
    public TrainerController(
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
            summary = "Trainer registration",
            description = "Public endpoint. Generates username and password.",
            security = {},
            responses = {
                    @ApiResponse(responseCode = "201", description = "Trainer registered"),
                    @ApiResponse(responseCode = "400", description = "Validation error")
            }
    )
    public ResponseEntity<RegistrationResponse> register(@Valid @RequestBody final TrainerRegistrationRequest request) {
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
            summary = "Get trainer profile",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile found"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    @Authorize
    public ResponseEntity<TrainerProfileResponse> get(@PathVariable("username") final String username) {
        return ResponseEntity.ok(profile(this.trainerService.findByUsername(new FindUsersDto(username))));
    }

    @PutMapping
    @Operation(
            summary = "Update trainer profile",
            description = "Specialization is read only",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Profile updated"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found")
            }
    )
    @Authorize(roles = User.Role.TRAINER)
    public ResponseEntity<TrainerProfileResponse> update(@Valid @RequestBody final UpdateTrainerRequest request) {
        return ResponseEntity.ok(profile(this.trainerService.updateProfile(request.toDto())));
    }

    @PatchMapping("/active")
    @Operation(
            summary = "Activate/De-activate trainer",
            description = "Not idempotent: repeating the same status returns 409",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Status changed"),
                    @ApiResponse(responseCode = "404", description = "Trainer not found"),
                    @ApiResponse(responseCode = "409", description = "Status is already set")
            }
    )
    @Authorize(roles = User.Role.TRAINER)
    public ResponseEntity<Void> changeActivity(@Valid @RequestBody final ChangeActivityRequest request) {
        this.trainerService.changeStatus(request.toDto());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{username}/trainings")
    @Operation(summary = "Get trainer trainings list")
    @Authorize
    public ResponseEntity<List<TrainingResponse>> trainings(
            @PathVariable("username") final String username,
            @RequestParam(value = "periodFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate periodTo,
            @RequestParam(value = "traineeName", required = false) final String traineeName
    ) {
        if (periodFrom != null && periodTo != null && periodFrom.isAfter(periodTo)) {
            throw new ValidationException("periodFrom", "must not be after periodTo");
        }
        return ResponseEntity.ok(this.trainingService.findByTrainer(
                new FindUserTrainingsDto(username, periodFrom, periodTo, traineeName, null)
        ).stream().map(TrainingResponse::ofTrainer).toList());
    }

    private TrainerProfileResponse profile(final TrainerResult trainer) {
        return TrainerProfileResponse.of(
                trainer,
                this.traineeService.findByTrainerUsername(new FindUsersDto(trainer.userResult().username()))
        );
    }

}
