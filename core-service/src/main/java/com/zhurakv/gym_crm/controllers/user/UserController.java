package com.zhurakv.gym_crm.controllers.user;

import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.security.CurrentUser;
import com.zhurakv.gym_crm.controllers.user.dtos.BecomeTrainerRequest;
import com.zhurakv.gym_crm.controllers.user.dtos.ChangeUserStatusRequest;
import com.zhurakv.gym_crm.controllers.user.dtos.UpdateUserRequest;
import com.zhurakv.gym_crm.controllers.user.dtos.UserProfileResponse;
import com.zhurakv.gym_crm.models.dtos.trainee.AttachTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainer.AttachTrainerDto;
import com.zhurakv.gym_crm.models.dtos.user.ChangeStatusDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "Account data, status and profiles of the current user")
public class UserController {

    private final UserService userService;
    private final TraineeService traineeService;
    private final TrainerService trainerService;

    @Autowired
    public UserController(
            final UserService userService,
            final TraineeService traineeService,
            final TrainerService trainerService
    ) {
        this.userService = userService;
        this.traineeService = traineeService;
        this.trainerService = trainerService;
    }

    @PutMapping("/me")
    @Authorize
    @Operation(
            summary = "Update current user",
            description = "Updates first name, last name, date of birth and address. Username cannot be changed.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User updated"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "401", description = "Missing or invalid access token"),
                    @ApiResponse(responseCode = "403", description = "Account is not active")
            }
    )
    public ResponseEntity<UserProfileResponse> update(
            @Parameter(hidden = true) @CurrentUser final UserResult user,
            @Valid @RequestBody final UpdateUserRequest request
    ) {
        return ResponseEntity.ok(UserProfileResponse.of(
                this.userService.update(request.toDto(user.entityResult().id()))
        ));
    }

    @PatchMapping("/status")
    @Authorize(statuses = {User.UserStatus.ACTIVE, User.UserStatus.SUSPENDED})
    @Operation(
            summary = "Change user status",
            description = "A user can switch own status between ACTIVE and SUSPENDED. "
                    + "Changing other users or setting BANNED requires the ADMIN role. "
                    + "Not idempotent: repeating the same status returns 409.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Status changed"),
                    @ApiResponse(responseCode = "403", description = "Not allowed"),
                    @ApiResponse(responseCode = "404", description = "User not found"),
                    @ApiResponse(responseCode = "409", description = "User already has this status")
            }
    )
    public ResponseEntity<UserProfileResponse> changeStatus(
            @Parameter(hidden = true) @CurrentUser final UserResult user,
            @Valid @RequestBody final ChangeUserStatusRequest request
    ) {
        final boolean admin = user.roles().contains(User.Role.ADMIN);
        if (!admin && (!user.username().equals(request.username()) || request.status() == User.UserStatus.BANNED)) {
            throw new ForbiddenException("Not allowed to set this status");
        }

        final UserResult target = this.userService.findByUsername(new FindUsersDto(request.username()))
                .orElseThrow(() -> new NotFoundException("User " + request.username() + " not found"));
        return ResponseEntity.ok(UserProfileResponse.of(this.userService.changeStatus(
                new ChangeStatusDto(target.entityResult().id(), request.status())
        )));
    }

    @PostMapping("/me/trainee-profile")
    @Authorize(roles = User.Role.TRAINER)
    @Operation(
            summary = "Become a trainee",
            description = "Attaches a trainee profile to the current trainer's user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Trainee profile created"),
                    @ApiResponse(responseCode = "403", description = "Not a trainer or not active"),
                    @ApiResponse(responseCode = "409", description = "Trainee profile already exists")
            }
    )
    public ResponseEntity<UserProfileResponse> becomeTrainee(
            @Parameter(hidden = true) @CurrentUser final UserResult user
    ) {
        this.traineeService.attachToUser(new AttachTraineeDto(user.entityResult().id()));
        return this.created(user);
    }

    @PostMapping("/me/trainer-profile")
    @Authorize(roles = User.Role.TRAINEE)
    @Operation(
            summary = "Become a trainer",
            description = "Attaches a trainer profile to the current trainee's user.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Trainer profile created"),
                    @ApiResponse(responseCode = "400", description = "Validation error"),
                    @ApiResponse(responseCode = "403", description = "Not a trainee or not active"),
                    @ApiResponse(responseCode = "409", description = "Trainer profile already exists")
            }
    )
    public ResponseEntity<UserProfileResponse> becomeTrainer(
            @Parameter(hidden = true) @CurrentUser final UserResult user,
            @Valid @RequestBody final BecomeTrainerRequest request
    ) {
        this.trainerService.attachToUser(new AttachTrainerDto(
                user.entityResult().id(),
                Set.of(request.specialization()),
                request.audiences() == null ? Set.of() : request.audiences()
        ));
        return this.created(user);
    }

    private ResponseEntity<UserProfileResponse> created(final UserResult user) {
        final UserResult updated = this.userService.findByUsername(new FindUsersDto(user.username()))
                .orElseThrow(() -> new NotFoundException("User " + user.username() + " not found"));
        return ResponseEntity.status(HttpStatus.CREATED).body(UserProfileResponse.of(updated));
    }

}
