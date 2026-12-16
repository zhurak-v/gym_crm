package com.zhurakv.gym_crm.models.dtos.user;

import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

public record ChangeStatusDto(
        @NotNull Long userId,
        @NotNull User.UserStatus status
) {}
