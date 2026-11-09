package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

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
    void findByProviderIdAndFindByEmailIgnoreAccountsOfOtherTypes() {
        // Arrange
        this.passwordWriter.save(passwordAccount(1L, "shared@gym.com", user(1L)));

        // Act
        final Optional<EmailAccount> foundByProviderId = this.reader.findByProviderId("shared@gym.com");
        final Optional<EmailAccount> foundByEmail = this.reader.findByEmail("shared@gym.com");

        // Assert
        assertTrue(foundByProviderId.isEmpty());
        assertTrue(foundByEmail.isEmpty());
    }

    @Test
    void findAccountsByUserReturnsUserAccountsOfAllTypes() {
        // Arrange
        final User owner = user(100L);
        final EmailAccount email = this.writer.save(emailAccount(1L, "owner@gym.com", owner));
        final PasswordAccount password = this.passwordWriter.save(passwordAccount(2L, "owner", owner));

        // Act
        final List<Account> accounts = this.reader.findAccountsByUser(100L);

        // Assert
        assertEquals(List.of(email, password), accounts);
    }

}
