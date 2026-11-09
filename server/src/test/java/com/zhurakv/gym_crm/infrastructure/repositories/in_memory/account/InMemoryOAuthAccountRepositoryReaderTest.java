package com.zhurakv.gym_crm.infrastructure.repositories.in_memory.account;

import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;
import com.zhurakv.gym_crm.infrastructure.repositories.in_memory.InMemoryRepositoryReaderContract;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.oAuthAccount;
import static com.zhurakv.gym_crm.infrastructure.repositories.in_memory.EntityFixtures.user;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryOAuthAccountRepositoryReaderTest extends InMemoryRepositoryReaderContract<OAuthAccount> {

    private static final String GOOGLE = "https://accounts.google.com";
    private static final String GITHUB = "https://github.com";

    private final InMemoryOAuthAccountRepositoryReader reader = new InMemoryOAuthAccountRepositoryReader();
    private final InMemoryOAuthAccountRepositoryWriter writer = new InMemoryOAuthAccountRepositoryWriter();

    @Override
    protected RepositoryReader<Long, OAuthAccount> reader() {
        return this.reader;
    }

    @Override
    protected Class<OAuthAccount> expectedEntityType() {
        return OAuthAccount.class;
    }

    @Override
    protected OAuthAccount newEntity(final long id) {
        return oAuthAccount(id);
    }

    @Override
    protected void persist(final OAuthAccount entity) {
        this.writer.save(entity);
    }

    @Test
    void findBySubjectAndIssuerReturnsAccountOfRequestedIssuerWhenSubjectIsShared() {
        // Arrange
        final OAuthAccount google = oAuthAccount(1L, "subject", GOOGLE, user(1L));
        final OAuthAccount github = oAuthAccount(2L, "subject", GITHUB, user(2L));
        this.writer.save(google);
        this.writer.save(github);

        // Act
        final Optional<OAuthAccount> foundGoogle = this.reader.findBySubjectAndIssuer("subject", GOOGLE);
        final Optional<OAuthAccount> foundGithub = this.reader.findBySubjectAndIssuer("subject", GITHUB);

        // Assert
        assertSame(google, foundGoogle.orElseThrow());
        assertSame(github, foundGithub.orElseThrow());
    }

    @Test
    void findBySubjectAndIssuerReturnsEmptyWhenOnlySubjectOrOnlyIssuerMatches() {
        // Arrange
        this.writer.save(oAuthAccount(1L, "subject", GOOGLE, user(1L)));

        // Act
        final Optional<OAuthAccount> onlySubjectMatches = this.reader.findBySubjectAndIssuer("subject", GITHUB);
        final Optional<OAuthAccount> onlyIssuerMatches = this.reader.findBySubjectAndIssuer("other", GOOGLE);

        // Assert
        assertTrue(onlySubjectMatches.isEmpty());
        assertTrue(onlyIssuerMatches.isEmpty());
    }

}
