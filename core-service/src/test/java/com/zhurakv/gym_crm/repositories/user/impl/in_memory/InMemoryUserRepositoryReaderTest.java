package com.zhurakv.gym_crm.repositories.user.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.pagination.Pagination;
import com.zhurakv.gym_crm.repositories.RepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryUserRepositoryReaderTest extends InMemoryRepositoryReaderContract<User> {

    private final InMemoryUserRepositoryReader reader = new InMemoryUserRepositoryReader();
    private final InMemoryUserRepositoryWriter writer = new InMemoryUserRepositoryWriter();

    @Override
    protected RepositoryReader<Long, User> reader() {
        return this.reader;
    }

    @Override
    protected Class<User> expectedEntityType() {
        return User.class;
    }

    @Override
    protected User newEntity(final long id) {
        return user(id);
    }

    @Override
    protected void persist(final User entity) {
        this.writer.save(entity);
    }

    @Test
    void findByUsernameReturnsUserWithMatchingUsername() {
        // Arrange
        final User user = user(1L);
        this.writer.save(user);
        this.writer.save(user(2L));

        // Act
        final Optional<User> found = this.reader.findByUsername(user.username());

        // Assert
        assertEquals(user, found.orElseThrow());
    }

    @Test
    void findByUsernameReturnsEmptyWhenUsernameIsUnknownOrDiffersInCase() {
        // Arrange
        final User user = user(1L);
        this.writer.save(user);

        // Act
        final Optional<User> unknown = this.reader.findByUsername("unknown.user");
        final Optional<User> otherCase = this.reader.findByUsername(user.username().toUpperCase());

        // Assert
        assertTrue(unknown.isEmpty());
        assertTrue(otherCase.isEmpty());
    }

    @Test
    void findByFullNameReturnsOnlyMatchingUsersSortedBySorter() {
        // Arrange
        final User first = new User(1L, "John", "Smith", "John.Smith", "p1", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User second = new User(2L, "John", "Smith", "John.Smith1", "p2", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User other = new User(3L, "John", "Doe", "John.Doe", "p3", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        this.writer.save(first);
        this.writer.save(second);
        this.writer.save(other);

        // Act
        final List<User> users = this.reader.findByFullName(
                "John", "Smith", Pagination.all(), Comparator.comparing(User::id).reversed());

        // Assert
        assertEquals(List.of(second, first), users);
    }

    @Test
    void findByFullNameAppliesPaginationAfterSorting() {
        // Arrange
        final User first = new User(1L, "John", "Smith", "John.Smith", "p1", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User second = new User(2L, "John", "Smith", "John.Smith1", "p2", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User third = new User(3L, "John", "Smith", "John.Smith2", "p3", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        this.writer.save(third);
        this.writer.save(first);
        this.writer.save(second);

        // Act
        final List<User> users = this.reader.findByFullName(
                "John", "Smith", Pagination.of(1, 1), Comparator.comparing(User::id));

        // Assert
        assertEquals(List.of(second), users);
    }

    @Test
    void findByFullNameReturnsEmptyListWhenNobodyMatches() {
        // Arrange
        this.writer.save(new User(1L, "John", "Smith", "John.Smith", "p1", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address"));

        // Act
        final List<User> users = this.reader.findByFullName(
                "John", "Doe", Pagination.all(), Comparator.comparing(User::id));

        // Assert
        assertTrue(users.isEmpty());
    }

}
