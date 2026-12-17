package com.zhurakv.gym_crm.services.auth;

import com.zhurakv.gym_crm.models.dtos.auth.CreateSessionDto;
import com.zhurakv.gym_crm.models.dtos.auth.SessionResult;
import com.zhurakv.gym_crm.models.entities.user.User;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public interface SessionService {
    @NotNull
    SessionResult create(@NotNull final CreateSessionDto dto);

    @NotNull
    SessionResult getActive(@NotNull final Long sessionId);

    void revoke(@NotNull final Long sessionId);

    int deleteExpired();
}