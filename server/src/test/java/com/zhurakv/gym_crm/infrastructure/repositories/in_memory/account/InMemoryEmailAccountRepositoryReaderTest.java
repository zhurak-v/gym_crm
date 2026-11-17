package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.*;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryEmailAccountRepositoryReaderTest extends InMemoryRepositoryReaderContract<EmailAccount> {

    private final InMemoryEmailAccountRepositoryReader reader = new InMemoryEmailAccountRepositoryReader();
    private final InMemoryEmailAccountRepositoryWriter writer = new InMemoryEmailAccountRepositoryWriter();
    private final InMemoryPasswordAccountRepositoryWriter passwordWriter =
            new InMemoryPasswordAccountRepositoryWriter();

    @Override
    protected RepositoryReader<Long, EmailAccount> reader() {
        return this.reader;
    }

    @Override
    protected Class<EmailAccount> expectedEntityType() {
        return EmailAccount.class;
    }

    @Override
    protected EmailAccount newEntity(final long id) {
        return emailAccount(id);
    }

    @Override
    protected void persist(final EmailAccount entity) {
        this.writer.save(entity);
    }

    @Test
    void findByEmailReturnsAccountWithMatchingEmail() {
        // Arrange
        final EmailAccount account = emailAccount(1L, "trainee@gym.com", user(1L));
        this.writer.save(emailAccount(2L, "trainer@gym.com", user(2L)));
        this.writer.save(account);

        // Act
        final Optional<EmailAccount> found = this.reader.findByEmail("trainee@gym.com");

        // Assert
        assertSame(account, found.orElseThrow());
    }

    @Test
    void findByEmailReturnsEmptyWhenEmailIsUnknown() {
        // Arrange
        this.writer.save(emailAccount(1L, "trainee@gym.com", user(1L)));

        // Act
        final Optional<EmailAccount> found = this.reader.findByEmail("unknown@gym.com");

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void findByEmailIgnoresAccountsOfOtherTypes() {
        // Arrange
        this.passwordWriter.save(passwordAccount(1L, "shared@gym.com", user(1L)));

        // Act
        final Optional<EmailAccount> found = this.reader.findByEmail("shared@gym.com");

        // Assert
        assertTrue(found.isEmpty());
    }

}