package com.zhurakv.gym_crm.services.auth;

import com.zhurakv.gym_crm.services.hasher.Hasher;

public interface PasswordHasher extends Hasher<String, String> {

    boolean verify(final String raw, final String hashed);

}
