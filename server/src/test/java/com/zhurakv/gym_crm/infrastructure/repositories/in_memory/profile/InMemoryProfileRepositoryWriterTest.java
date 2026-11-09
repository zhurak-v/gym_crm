package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.profile;

import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryWriterContract;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.profile;

class InMemoryProfileRepositoryWriterTest extends InMemoryRepositoryWriterContract<Profile> {

    private final InMemoryProfileRepositoryWriter writer = new InMemoryProfileRepositoryWriter();
    private final InMemoryProfileRepositoryReader reader = new InMemoryProfileRepositoryReader();

    @Override
    protected RepositoryWriter<Long, Profile> writer() {
        return this.writer;
    }

    @Override
    protected RepositoryReader<Long, Profile> reader() {
        return this.reader;
    }

    @Override
    protected Class<Profile> expectedEntityType() {
        return Profile.class;
    }

    @Override
    protected Profile newEntity(final long id) {
        return profile(id);
    }

}
