package com.zhurakv.gym_crm.repositories.auth;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public interface SessionRepositoryReader extends RepositoryReader<Long, Session> {

    @NotNull
    List<Session> findByUser(@NotNull final Long userId);

    @NotNull
    List<Session> findExpired(@NotNull final Instant now);

}
