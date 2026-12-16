package com.zhurakv.gym_crm.services.auth;

import com.zhurakv.gym_crm.models.auth.GeneratedPassword;

public interface CredentialsService {

    GeneratedPassword generate();

}