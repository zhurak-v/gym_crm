package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.profile;

import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.repositories.profile.ProfileRepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public final class InMemoryProfileRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Profile>
        implements ProfileRepositoryWriter {

    public InMemoryProfileRepositoryWriter() {
        super(Long.class, Profile.class);
    }

    @Override
    public Profile save(final Profile entity) {
        final Storage<Long, Profile> profileStorage = this.storage();

        this.requireUnique(profileStorage, entity.id());

        return this.put(profileStorage, entity);
    }

    @Override
    public Profile update(final Profile entity) {
        final Storage<Long, Profile> profileStorage = this.storage();

        this.requireExists(profileStorage, entity.id());

        return this.put(profileStorage, entity);
    }

    @Override
    public Profile delete(final Long id) {
        final Storage<Long, Profile> profileStorage = this.storage();

        this.requireExists(profileStorage, id);

        return profileStorage.remove(id);
    }

}