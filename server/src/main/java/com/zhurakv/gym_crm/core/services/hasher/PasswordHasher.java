package com.zhurakv.gym_crm.core.services.hasher;

public interface PasswordHasher extends Hasher<String, String> {

    boolean verify(final String raw, final String hashed);

}
