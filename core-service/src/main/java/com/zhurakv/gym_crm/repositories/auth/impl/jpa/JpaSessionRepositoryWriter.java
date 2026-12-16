package com.zhurakv.gym_crm.repositories.auth.impl.jpa;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryWriter;
import jakarta.persistence.EntityManager;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

@Primary
@Repository
public class JpaSessionRepositoryWriter
        extends JpaRepositoryWriter<Long, Session>
        implements SessionRepositoryWriter {

    public JpaSessionRepositoryWriter(final EntityManager entityManager) {
        super(Long.class, Session.class, entityManager);
    }

}