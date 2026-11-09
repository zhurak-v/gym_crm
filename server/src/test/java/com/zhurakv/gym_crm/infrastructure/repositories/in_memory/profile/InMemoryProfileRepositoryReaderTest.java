package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.profile;

import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.profile;
import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryProfileRepositoryReaderTest extends InMemoryRepositoryReaderContract<Profile> {

    private final InMemoryProfileRepositoryReader reader = new InMemoryProfileRepositoryReader();
    private final InMemoryProfileRepositoryWriter writer = new InMemoryProfileRepositoryWriter();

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

    @Override
    protected void persist(final Profile entity) {
        this.writer.save(entity);
    }

    @Test
    void findByUserIdReturnsProfileOwnedByUser() {
        // Arrange
        final Profile profile = profile(1L, user(20L));
        this.writer.save(profile(2L, user(10L)));
        this.writer.save(profile);

        // Act
        final Optional<Profile> found = this.reader.findByUserId(20L);

        // Assert
        assertSame(profile, found.orElseThrow());
    }

    @Test
    void findByUserIdReturnsEmptyWhenIdMatchesOnlyProfileId() {
        // Arrange
        this.writer.save(profile(1L, user(10L)));

        // Act
        final Optional<Profile> found = this.reader.findByUserId(1L);

        // Assert
        assertTrue(found.isEmpty());
    }

}
