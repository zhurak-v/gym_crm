package com.zhurakv.gym_crm.core.repositories.profile;

import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import jakarta.validation.constraints.NotNull;

import java.util.Optional;

public interface ProfileRepositoryReader extends RepositoryReader<Long, Profile> {

    @NotNull
    Optional<Profile> findByUserId(@NotNull final Long userId);

}