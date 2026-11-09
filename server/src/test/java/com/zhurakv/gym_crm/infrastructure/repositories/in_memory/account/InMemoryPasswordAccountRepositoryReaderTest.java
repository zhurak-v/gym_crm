package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.passwordAccount;
import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryPasswordAccountRepositoryReaderTest extends InMemoryRepositoryReaderContract<PasswordAccount> {

    private final InMemoryPasswordAccountRepositoryReader reader = new InMemoryPasswordAccountRepositoryReader();
    private final InMemoryPasswordAccountRepositoryWriter writer = new InMemoryPasswordAccountRepositoryWriter();

    @Override
    protected RepositoryReader<Long, PasswordAccount> reader() {
        return this.reader;
    }

    @Override
    protected Class<PasswordAccount> expectedEntityType() {
        return PasswordAccount.class;
    }

    @Override
    protected PasswordAccount newEntity(final long id) {
        return passwordAccount(id);
    }

    @Override
    protected void persist(final PasswordAccount entity) {
        this.writer.save(entity);
    }

    @Test
    void findByLoginReturnsAccountWithMatchingLogin() {
        // Arrange
        final PasswordAccount account = passwordAccount(1L, "john.doe", user(1L));
        this.writer.save(passwordAccount(2L, "jane.doe", user(2L)));
        this.writer.save(account);

        // Act
        final Optional<PasswordAccount> found = this.reader.findByLogin("john.doe");

        // Assert
        assertSame(account, found.orElseThrow());
    }

    @Test
    void findByLoginReturnsEmptyWhenLoginDiffersOnlyInLetterCase() {
        // Arrange
        this.writer.save(passwordAccount(1L, "john.doe", user(1L)));

        // Act
        final Optional<PasswordAccount> found = this.reader.findByLogin("John.Doe");

        // Assert
        assertTrue(found.isEmpty());
    }

}
