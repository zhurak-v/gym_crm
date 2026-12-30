package com.zhurakv.gym_crm.controllers;

import java.util.Set;

import com.zhurakv.gym_crm.controllers.security.Authorize;
import com.zhurakv.gym_crm.controllers.security.CurrentUser;
import com.zhurakv.gym_crm.controllers.dto.BecomeTrainerRequest;
import com.zhurakv.gym_crm.controllers.dto.ChangeUserStatusRequest;
import com.zhurakv.gym_crm.controllers.dto.UpdateUserRequest;
import com.zhurakv.gym_crm.controllers.dto.UserProfileResponse;
import com.zhurakv.gym_crm.facades.UserFacade;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.models.dtos.trainee.AttachTraineeDto;
import com.zhurakv.gym_crm.models.dtos.trainer.AttachTrainerDto;
import com.zhurakv.gym_crm.models.dtos.user.ChangeStatusDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import com.zhurakv.gym_crm.models.exceptions.NotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/users")
@Tag(name = "Users", description = "Account lookup, updates, status and role profiles")
public class UserController {

    private final UserFacade userFacade;

    @Autowired
    public UserController(final UserFacade userFacade) {
        this.userFacade = userFacade;
    }

    @GetMapping("/me")
    @Authorize(statuses = {User.UserStatus.ACTIVE, User.UserStatus.SUSPENDED, User.UserStatus.BANNED})
    @Operation(
            summary = "Get current user",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User profile returned"),
                    @ApiResponse(responseCode = "401", description = "Missing or invalid access token"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    public ResponseEntity<UserProfileResponse> me(
            @Parameter(hidden = true) @CurrentUser final UserResult user
    ) {
        return ResponseEntity.ok(this.userFacade.me(user));
    }

    @GetMapping("/{username}")
    @Authorize
    @Operation(
            summary = "Find user by username",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User found"),
                    @ApiResponse(responseCode = "401", description = "Missing or invalid access token"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    public ResponseEntity<UserProfileResponse> get(@PathVariable("username") final String username) {
        return ResponseEntity.ok(this.userFacade.get(username));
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
        return ResponseEntity.status(HttpStatus.CREATED).body(this.userFacade.becomeTrainee(user));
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
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(this.userFacade.becomeTrainer(user, request));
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
        return ResponseEntity.ok(this.userFacade.update(user, request));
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
        return ResponseEntity.ok(this.userFacade.changeStatus(user, request));
    }

    @DeleteMapping("/{id}")
    @Authorize(statuses = {User.UserStatus.ACTIVE, User.UserStatus.SUSPENDED})
    @Operation(
            summary = "Delete user by id",
            description = "A user can delete own account; deleting other users requires the ADMIN role.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "User deleted"),
                    @ApiResponse(responseCode = "403", description = "Not allowed"),
                    @ApiResponse(responseCode = "404", description = "User not found")
            }
    )
    public ResponseEntity<Void> delete(
            @Parameter(hidden = true) @CurrentUser final UserResult user,
            @PathVariable("id") final Long id
    ) {
        this.userFacade.delete(user, id);
        return ResponseEntity.ok().build();
    }

}
