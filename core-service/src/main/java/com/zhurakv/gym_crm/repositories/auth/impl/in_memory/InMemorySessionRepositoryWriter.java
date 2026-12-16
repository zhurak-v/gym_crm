package com.zhurakv.gym_crm.repositories.auth.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.auth.Session;
import com.zhurakv.gym_crm.repositories.auth.SessionRepositoryWriter;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryWriter;
import org.springframework.stereotype.Service;

@Service
public class InMemorySessionRepositoryWriter
        extends InMemoryRepositoryWriter<Long, Session>
        implements SessionRepositoryWriter {

    public InMemorySessionRepositoryWriter() {
        super(Long.class, Session.class);
    }

}