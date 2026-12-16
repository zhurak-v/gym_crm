package com.zhurakv.gym_crm.repositories.user.impl.jpa;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryWriter;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public class JpaUserRepositoryWriter
        extends JpaRepositoryWriter<Long, User>
        implements UserRepositoryWriter {

    public JpaUserRepositoryWriter(final EntityManager entityManager) {
        super(Long.class, User.class, entityManager);
    }

}