package com.zhurakv.gym_crm.repositories.user.impl.jpa;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReaderContract;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

class JpaUserRepositoryReaderTest extends JpaRepositoryReaderContract<User> {

    @Override
    protected JpaRepositoryReader<Long, User> createReader(final EntityManager entityManager) {
        return new JpaUserRepositoryReader(entityManager);
    }

    @Override
    protected Class<User> expectedEntityType() {
        return User.class;
    }

    @Override
    protected User newEntity(final long id) {
        return user(id);
    }

    @Test
    void findByFullNameAppliesSortingAndPaginationToMatchingUsers() {
        // Arrange
        final User first = new User(1L, "John", "Smith", "John.Smith", "p1", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User second = new User(2L, "John", "Smith", "John.Smith1", "p2", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final User third = new User(3L, "John", "Smith", "John.Smith2", "p3", Set.of(User.Role.TRAINEE), LocalDate.of(1990, 1, 1), "Address");
        final QueryStub<User, User> stub = this.stubEntityQuery(List.of(third, first, second));
        final JpaUserRepositoryReader userReader = (JpaUserRepositoryReader) this.reader();

        // Act
        final List<User> users = userReader.findByFullName(
                "John", "Smith", page(1, 1), Comparator.comparing(User::id));

        // Assert
        assertEquals(List.of(second), users);
        verify(this.criteriaBuilder()).equal(stub.root().get("firstName"), "John");
        verify(this.criteriaBuilder()).equal(stub.root().get("lastName"), "Smith");
    }

    @Test
    void findByFullNameReturnsEmptyListWhenNoUserMatches() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaUserRepositoryReader userReader = (JpaUserRepositoryReader) this.reader();

        // Act
        final List<User> users = userReader.findByFullName(
                "John", "Doe", all(), Comparator.comparing(User::id));

        // Assert
        assertTrue(users.isEmpty());
    }

    @Test
    void findByUsernameReturnsUserWhenFound() {
        // Arrange
        final User entity = user(1L);
        final QueryStub<User, User> stub = this.stubEntityQuery(List.of(entity));
        final JpaUserRepositoryReader userReader = (JpaUserRepositoryReader) this.reader();

        // Act
        final Optional<User> found = userReader.findByUsername(entity.username());

        // Assert
        assertEquals(entity, found.orElseThrow());
        verify(this.criteriaBuilder()).equal(stub.root().get("username"), entity.username());
    }

    @Test
    void findByUsernameReturnsEmptyWhenUserDoesNotExist() {
        // Arrange
        this.stubEntityQuery(List.of());
        final JpaUserRepositoryReader userReader = (JpaUserRepositoryReader) this.reader();

        // Act
        final Optional<User> found = userReader.findByUsername("unknown");

        // Assert
        assertTrue(found.isEmpty());
    }

}
