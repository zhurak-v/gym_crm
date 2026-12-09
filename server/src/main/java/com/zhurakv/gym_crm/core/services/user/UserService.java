package com.zhurakv.gym_crm.core.services.user;

import com.zhurakv.gym_crm.core.models.dtos.DeleteDto;
import com.zhurakv.gym_crm.core.models.dtos.user.CreateUserDto;
import com.zhurakv.gym_crm.core.models.dtos.user.FindUsersDto;
import com.zhurakv.gym_crm.core.models.dtos.user.UpdateUserDto;
import com.zhurakv.gym_crm.core.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface UserService {

    @NotNull
    Optional<UserResult> findByUsername(@NotNull final FindUsersDto dto);

    @NotNull
    User create(@NotNull final CreateUserDto dto);

    @NotNull
    UserResult delete(@NotNull final DeleteDto dto);

    @NotNull
    UserResult update(@NotNull final UpdateUserDto dto);

}
