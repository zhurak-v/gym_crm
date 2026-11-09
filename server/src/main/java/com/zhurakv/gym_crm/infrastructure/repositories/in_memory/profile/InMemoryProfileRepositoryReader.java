package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.profile;

import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.repositories.profile.ProfileRepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public final class InMemoryProfileRepositoryReader
        extends InMemoryRepositoryReader<Long, Profile>
        implements ProfileRepositoryReader {

    public InMemoryProfileRepositoryReader() {
        super(Long.class, Profile.class);
    }

    @Override
    public Optional<Profile> findByUserId(final Long userId) {
        return this.storage().values().stream()
                .filter(p -> p.user().id().equals(userId))
                .findFirst();
    }

}