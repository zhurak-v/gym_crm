package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.auth.GeneratedPassword;
import com.zhurakv.gym_crm.services.auth.CredentialsService;
import com.zhurakv.gym_crm.services.generator.password.PasswordGenerator;
import com.zhurakv.gym_crm.services.hasher.PasswordHasher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DefaultCredentialsService implements CredentialsService {

    private final PasswordGenerator passwordGenerator;
    private final PasswordHasher passwordHasher;

    @Autowired
    public DefaultCredentialsService(
            final PasswordGenerator passwordGenerator,
            final PasswordHasher passwordHasher
    ) {
        this.passwordGenerator = passwordGenerator;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public GeneratedPassword generate() {
        final String raw = this.passwordGenerator.generate();
        return new GeneratedPassword(raw, this.passwordHasher.hash(raw));
    }

}