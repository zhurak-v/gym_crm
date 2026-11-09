package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * {@code Account} has no dedicated writer, so its storage is populated through account subtype writers.
 */
class InMemoryAccountRepositoryReaderTest extends InMemoryRepositoryReaderContract<Account> {

    private final InMemoryAccountRepositoryReader<Account> reader =
            new InMemoryAccountRepositoryReader<>(Account.class);
    private final InMemoryEmailAccountRepositoryWriter emailWriter = new InMemoryEmailAccountRepositoryWriter();
    private final InMemoryPasswordAccountRepositoryWriter passwordWriter =
            new InMemoryPasswordAccountRepositoryWriter();
    private final InMemoryOAuthAccountRepositoryWriter oAuthWriter = new InMemoryOAuthAccountRepositoryWriter();

    @Override
    protected RepositoryReader<Long, Account> reader() {
        return this.reader;
    }

    @Override
    protected Class<Account> expectedEntityType() {
        return Account.class;
    }

    @Override
    protected Account newEntity(final long id) {
        return emailAccount(id);
    }

    @Override
    protected void persist(final Account entity) {
        this.emailWriter.save((EmailAccount) entity);
    }

    @Test
    void findByProviderIdReturnsAccountOfEveryAccountType() {
        // Arrange
        final EmailAccount email = this.emailWriter.save(emailAccount(1L));
        final PasswordAccount password = this.passwordWriter.save(passwordAccount(2L));
        final OAuthAccount oAuth = this.oAuthWriter.save(oAuthAccount(3L));

        // Act
        final Optional<Account> foundEmail = this.reader.findByProviderId(email.providerId());
        final Optional<Account> foundPassword = this.reader.findByProviderId(password.providerId());
        final Optional<Account> foundOAuth = this.reader.findByProviderId(oAuth.providerId());

        // Assert
        assertSame(email, foundEmail.orElseThrow());
        assertSame(password, foundPassword.orElseThrow());
        assertSame(oAuth, foundOAuth.orElseThrow());
    }

    @Test
    void findByProviderIdReturnsEmptyWhenProviderIdIsUnknown() {
        // Arrange
        this.emailWriter.save(emailAccount(1L));

        // Act
        final Optional<Account> found = this.reader.findByProviderId("missing@gym.com");

        // Assert
        assertTrue(found.isEmpty());
    }

    @Test
    void findAccountsByUserReturnsOnlyAccountsOwnedByUserInWriteOrder() {
        // Arrange
        final User owner = user(100L);
        final EmailAccount email = this.emailWriter.save(emailAccount(1L, "owner@gym.com", owner));
        final PasswordAccount password = this.passwordWriter.save(passwordAccount(2L, "owner", owner));
        this.oAuthWriter.save(oAuthAccount(3L, "other", "https://issuer.example", user(200L)));

        // Act
        final List<Account> accounts = this.reader.findAccountsByUser(100L);

        // Assert
        assertEquals(List.of(email, password), accounts);
    }

    @Test
    void findAccountsByUserReturnsEmptyListWhenUserHasNoAccounts() {
        // Arrange
        this.emailWriter.save(emailAccount(1L, "owner@gym.com", user(100L)));

        // Act
        final List<Account> accounts = this.reader.findAccountsByUser(200L);

        // Assert
        assertTrue(accounts.isEmpty());
    }

}
