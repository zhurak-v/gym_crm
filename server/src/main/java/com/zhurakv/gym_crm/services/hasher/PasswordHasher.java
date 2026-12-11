package com.zhurakv.gym_crm.services.hasher;

public interface PasswordHasher extends Hasher<String, String> {

    boolean verify(final String raw, final String hashed);

}
