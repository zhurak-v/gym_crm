package com.zhurakv.gym_crm.facades;

import java.util.Set;

import com.zhurakv.gym_crm.controllers.dto.BecomeTrainerRequest;
import com.zhurakv.gym_crm.controllers.dto.ChangeUserStatusRequest;
import com.zhurakv.gym_crm.controllers.dto.UpdateUserRequest;
import com.zhurakv.gym_crm.controllers.dto.UserProfileResponse;
import com.zhurakv.gym_crm.models.dtos.DeleteDto;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserFacade {

    private final UserService userService;
    private final TraineeService traineeService;
    private final TrainerService trainerService;

    @Autowired
    public UserFacade(
            final UserService userService,
            final TraineeService traineeService,
            final TrainerService trainerService
    ) {
        this.userService = userService;
        this.traineeService = traineeService;
        this.trainerService = trainerService;
    }

    public UserProfileResponse me(final UserResult user) {
        return UserProfileResponse.of(this.requireUser(user.username()));
    }

    public UserProfileResponse get(final String username) {
        return UserProfileResponse.of(this.requireUser(username));
    }

    public UserProfileResponse becomeTrainee(final UserResult user) {
        this.traineeService.attachToUser(new AttachTraineeDto(user.entityResult().id()));
        return UserProfileResponse.of(this.requireUser(user.username()));
    }

    public UserProfileResponse becomeTrainer(final UserResult user, final BecomeTrainerRequest request) {
        this.trainerService.attachToUser(new AttachTrainerDto(
                user.entityResult().id(),
                Set.of(request.specialization())
        ));
        return UserProfileResponse.of(this.requireUser(user.username()));
    }

    public UserProfileResponse update(final UserResult user, final UpdateUserRequest request) {
        return UserProfileResponse.of(this.userService.update(request.toDto(user.entityResult().id())));
    }

    public UserProfileResponse changeStatus(final UserResult user, final ChangeUserStatusRequest request) {
        final boolean admin = user.roles().contains(User.Role.ADMIN);
        if (!admin && (!user.username().equals(request.username()) || request.status() == User.UserStatus.BANNED)) {
            throw new ForbiddenException("Not allowed to set this status");
        }

        final UserResult target = this.requireUser(request.username());
        return UserProfileResponse.of(this.userService.changeStatus(
                new ChangeStatusDto(target.entityResult().id(), request.status())
        ));
    }

    public void delete(final UserResult user, final Long id) {
        final boolean admin = user.roles().contains(User.Role.ADMIN);
        if (!admin && !user.entityResult().id().equals(id)) {
            throw new ForbiddenException("Not allowed to delete another user");
        }
        this.userService.delete(new DeleteDto(id));
    }

    private UserResult requireUser(final String username) {
        return this.userService.findByUsername(new FindUsersDto(username))
                .orElseThrow(() -> new NotFoundException("User " + username + " not found"));
    }

}
