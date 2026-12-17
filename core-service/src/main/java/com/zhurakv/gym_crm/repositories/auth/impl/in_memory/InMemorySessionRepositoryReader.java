package com.zhurakv.gym_crm.repositories.auth.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class InMemorySessionRepositoryReader
        extends InMemoryRepositoryReader<Long, Session>
        implements SessionRepositoryReader {

    public InMemorySessionRepositoryReader() {
        super(Long.class, Session.class);
    }

    @Override
    public List<Session> findByUser(final Long userId) {
        return this.storage().values()
                .stream()
                .filter(session -> session.user() != null)
                .filter(session -> userId.equals(session.user().id()))
                .toList();
    }

    @Override
    public List<Session> findExpired(final Instant now) {
        return this.storage().values()
                .stream()
                .filter(session -> !session.expiresAt().isAfter(now))
                .toList();
    }

}
