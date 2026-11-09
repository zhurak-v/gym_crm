package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.permission;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.permission;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryPermissionRepositoryReaderTest extends InMemoryRepositoryReaderContract<Permission> {

    private final InMemoryPermissionRepositoryReader reader = new InMemoryPermissionRepositoryReader();
    private final InMemoryPermissionRepositoryWriter writer = new InMemoryPermissionRepositoryWriter();

    @Override
    protected RepositoryReader<Long, Permission> reader() {
        return this.reader;
    }

    @Override
    protected Class<Permission> expectedEntityType() {
        return Permission.class;
    }

    @Override
    protected Permission newEntity(final long id) {
        return permission(id);
    }

    @Override
    protected void persist(final Permission entity) {
        this.writer.save(entity);
    }

    @Test
    void findByServiceAndActionReturnsPermissionMatchingBothValues() {
        // Arrange
        final Permission read = permission(1L, "trainee", "read");
        final Permission write = permission(2L, "trainee", "write");
        this.writer.save(read);
        this.writer.save(write);

        // Act
        final Optional<Permission> found = this.reader.findByServiceAndAction("trainee", "write");

        // Assert
        assertSame(write, found.orElseThrow());
    }

    @Test
    void findByServiceAndActionReturnsEmptyWhenOnlyServiceOrOnlyActionMatches() {
        // Arrange
        this.writer.save(permission(1L, "trainee", "read"));
        this.writer.save(permission(2L, "trainer", "write"));

        // Act
        final Optional<Permission> serviceAndActionFromDifferentPermissions =
                this.reader.findByServiceAndAction("trainee", "write");
        final Optional<Permission> onlyActionMatches = this.reader.findByServiceAndAction("unknown", "read");

        // Assert
        assertTrue(serviceAndActionFromDifferentPermissions.isEmpty());
        assertTrue(onlyActionMatches.isEmpty());
    }

}
