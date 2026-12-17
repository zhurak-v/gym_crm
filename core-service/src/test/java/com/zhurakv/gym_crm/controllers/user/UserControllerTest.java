package com.zhurakv.gym_crm.controllers.user;

import com.zhurakv.gym_crm.controllers.user.dtos.ChangeUserStatusRequest;
import com.zhurakv.gym_crm.controllers.user.dtos.UserProfileResponse;
import com.zhurakv.gym_crm.models.dtos.EntityResult;
import com.zhurakv.gym_crm.models.dtos.user.ChangeStatusDto;
import com.zhurakv.gym_crm.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import com.zhurakv.gym_crm.models.record.RecordState;
import com.zhurakv.gym_crm.services.trainee.TraineeService;
import com.zhurakv.gym_crm.services.trainer.TrainerService;
import com.zhurakv.gym_crm.services.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;
    @Mock
    private TraineeService traineeService;
    @Mock
    private TrainerService trainerService;

    private UserController controller;

    @BeforeEach
    void setUp() {
        this.controller = new UserController(this.userService, this.traineeService, this.trainerService);
    }

    @Test
    void userCanChangeOwnStatus() {
        // Arrange
        final UserResult user = user(1L, "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE));
        final UserResult suspended = user(1L, "John.Smith", User.UserStatus.SUSPENDED, Set.of(User.Role.TRAINEE));
        when(this.userService.findByUsername(new FindUsersDto("John.Smith"))).thenReturn(Optional.of(user));
        when(this.userService.changeStatus(new ChangeStatusDto(1L, User.UserStatus.SUSPENDED))).thenReturn(suspended);

        // Act
        final ResponseEntity<UserProfileResponse> response = this.controller.changeStatus(
                user, new ChangeUserStatusRequest("John.Smith", User.UserStatus.SUSPENDED)
        );

        // Assert
        assertEquals(User.UserStatus.SUSPENDED, response.getBody().status());
    }

    @Test
    void userCannotChangeStatusOfAnotherUser() {
        // Arrange
        final UserResult user = user(1L, "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE));

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> this.controller.changeStatus(
                user, new ChangeUserStatusRequest("Jane.Doe", User.UserStatus.SUSPENDED)
        ));
        verifyNoInteractions(this.userService);
    }

    @Test
    void userCannotBanThemselves() {
        // Arrange
        final UserResult user = user(1L, "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINEE));

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> this.controller.changeStatus(
                user, new ChangeUserStatusRequest("John.Smith", User.UserStatus.BANNED)
        ));
    }

    @Test
    void adminCanBanAnotherUser() {
        // Arrange
        final UserResult admin = user(9L, "Admin.User", User.UserStatus.ACTIVE, Set.of(User.Role.ADMIN));
        final UserResult target = user(2L, "Jane.Doe", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINER));
        when(this.userService.findByUsername(new FindUsersDto("Jane.Doe"))).thenReturn(Optional.of(target));
        when(this.userService.changeStatus(new ChangeStatusDto(2L, User.UserStatus.BANNED)))
                .thenReturn(user(2L, "Jane.Doe", User.UserStatus.BANNED, Set.of(User.Role.TRAINER)));

        // Act
        final ResponseEntity<UserProfileResponse> response = this.controller.changeStatus(
                admin, new ChangeUserStatusRequest("Jane.Doe", User.UserStatus.BANNED)
        );

        // Assert
        assertEquals(User.UserStatus.BANNED, response.getBody().status());
    }

    @Test
    void becomeTraineeAttachesProfileAndReturnsUpdatedUser() {
        // Arrange
        final UserResult trainer = user(1L, "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINER));
        final UserResult both = user(1L, "John.Smith", User.UserStatus.ACTIVE, Set.of(User.Role.TRAINER, User.Role.TRAINEE));
        when(this.userService.findByUsername(new FindUsersDto("John.Smith"))).thenReturn(Optional.of(both));

        // Act
        final ResponseEntity<UserProfileResponse> response = this.controller.becomeTrainee(trainer);

        // Assert
        verify(this.traineeService).attachToUser(new com.zhurakv.gym_crm.models.dtos.trainee.AttachTraineeDto(1L));
        assertEquals(201, response.getStatusCode().value());
        assertEquals(Set.of(User.Role.TRAINER, User.Role.TRAINEE), response.getBody().roles());
    }

    private static UserResult user(
            final Long id,
            final String username,
            final User.UserStatus status,
            final Set<User.Role> roles
    ) {
        return new UserResult(
                new EntityResult(id, Instant.now(), null, RecordState.ACTIVE),
                "First", "Last", username, status, roles, null, null
        );
    }

}
