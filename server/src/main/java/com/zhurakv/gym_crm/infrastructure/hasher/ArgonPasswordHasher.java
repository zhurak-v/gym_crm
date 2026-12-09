package com.zhurakv.gym_crm.infrastructure.hasher;

import com.zhurakv.gym_crm.core.services.hasher.PasswordHasher;
import de.mkammerer.argon2.Argon2;
import de.mkammerer.argon2.Argon2Factory;
import org.springframework.stereotype.Service;

@Service
public class ArgonPasswordHasher implements PasswordHasher {

    private static final Argon2 ARGON_2 = Argon2Factory.create(
            Argon2Factory.Argon2Types.ARGON2id,
            16,
            32
    );

    private static final int ITERATIONS = 3;
    private static final int MEMORY = 65536;
    private static final int PARALLELISM = 1;

    public ArgonPasswordHasher() {}

    @Override
    public boolean verify(final String password, final String hashed) {
        final char[] passwordChars = password.toCharArray();

        try {
            return ARGON_2.verify(hashed, passwordChars);
        } finally {
            ARGON_2.wipeArray(passwordChars);
        }
    }

    @Override
    public String hash(final String password) {
        final char[] passwordChars = password.toCharArray();
        try {
            return ARGON_2.hash(
                    ITERATIONS,
                    MEMORY,
                    PARALLELISM,
                    passwordChars
            );
        } finally {
            ARGON_2.wipeArray(passwordChars);
        }
    }

}
