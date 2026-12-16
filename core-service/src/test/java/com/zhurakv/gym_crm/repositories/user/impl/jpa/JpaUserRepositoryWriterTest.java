package com.zhurakv.gym_crm.repositories.user.impl.jpa;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriterContract;
import jakarta.persistence.EntityManager;

import static com.zhurakv.gym_crm.repositories.impl.in_memory.EntityFixtures.user;

class JpaUserRepositoryWriterTest extends JpaRepositoryWriterContract<User> {

    @Override
    protected JpaRepositoryWriter<Long, User> createWriter(final EntityManager entityManager) {
        return new JpaUserRepositoryWriter(entityManager);
    }

    @Override
    protected Class<User> expectedEntityType() {
        return User.class;
    }

    @Override
    protected User newEntity(final long id) {
        return user(id);
    }

}
