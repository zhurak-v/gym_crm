package com.zhurakv.gym_crm.repositories.auth.impl.jpa;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriterContract;
import jakarta.persistence.EntityManager;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.session;

class JpaSessionRepositoryWriterTest extends JpaRepositoryWriterContract<Session> {

    @Override
    protected JpaRepositoryWriter<Long, Session> createWriter(final EntityManager entityManager) {
        return new JpaSessionRepositoryWriter(entityManager);
    }

    @Override
    protected Class<Session> expectedEntityType() {
        return Session.class;
    }

    @Override
    protected Session newEntity(final long id) {
        return session(id);
    }

}
