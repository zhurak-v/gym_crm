package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.role;

import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.permission;
import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.role;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryRoleRepositoryReaderTest extends InMemoryRepositoryReaderContract<Role> {

    private final InMemoryRoleRepositoryReader reader = new InMemoryRoleRepositoryReader();
    private final InMemoryRoleRepositoryWriter writer = new InMemoryRoleRepositoryWriter();

    private final Permission read = permission(1L, "trainee", "read");
    private final Permission write = permission(2L, "trainee", "write");
    private final Permission delete = permission(3L, "trainee", "delete");

    @Override
    protected RepositoryReader<Long, Role> reader() {
        return this.reader;
    }

    @Override
    protected Class<Role> expectedEntityType() {
        return Role.class;
    }

    @Override
    protected Role newEntity(final long id) {
        return role(id);
    }

    @Override
    protected void persist(final Role entity) {
        this.writer.save(entity);
    }

    @Test
    void findByNameReturnsRoleWithMatchingName() {
        // Arrange
        final Role admin = role(1L, "ADMIN", Set.of());
        this.writer.save(admin);
        this.writer.save(role(2L, "TRAINER", Set.of()));

        // Act
        final Optional<Role> found = this.reader.findByName("ADMIN");

        // Assert
        assertSame(admin, found.orElseThrow());
    }

    @Test
    void findByNameReturnsEmptyWhenNameDiffersOnlyInLetterCase() {
        // Arrange
        this.writer.save(role(1L, "ADMIN", Set.of()));

        // Act
        final Optional<Role> found = this.reader.findByName("admin");

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void findByPermissionsReturnsRolesContainingAllRequestedPermissions() {
        // Arrange
        final Role admin = role(1L, "ADMIN", Set.of(this.read, this.write, this.delete));
        final Role editor = role(2L, "EDITOR", Set.of(this.read, this.write));
        final Role viewer = role(3L, "VIEWER", Set.of(this.read));
        List.of(admin, editor, viewer).forEach(this.writer::save);

        // Act
        final List<Role> withReadAndWrite = this.reader.findByPermissions(List.of(this.read, this.write));
        final List<Role> withDelete = this.reader.findByPermissions(List.of(this.delete));

        // Assert
        assertEquals(List.of(admin, editor), withReadAndWrite);
        assertEquals(List.of(admin), withDelete);
    }

    @Test
    void findByPermissionsReturnsAllRolesWhenPermissionListIsEmpty() {
        // Arrange
        final Role admin = role(1L, "ADMIN", Set.of(this.read));
        final Role guest = role(2L, "GUEST", Set.of());
        this.writer.save(admin);
        this.writer.save(guest);

        // Act
        final List<Role> roles = this.reader.findByPermissions(List.of());

        // Assert
        assertEquals(List.of(admin, guest), roles);
    }

    @Test
    void findByPermissionsReturnsEmptyListWhenNoRoleContainsRequestedPermissions() {
        // Arrange
        this.writer.save(role(1L, "VIEWER", Set.of(this.read)));

        // Act
        final List<Role> roles = this.reader.findByPermissions(List.of(this.delete));

        // Assert
        assertTrue(roles.isEmpty());
    }

}
