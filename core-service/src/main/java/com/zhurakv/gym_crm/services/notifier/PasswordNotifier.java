package com.zhurakv.gym_crm.services.notifier;

import com.zhurakv.gym_crm.models.dtos.user.UserResult;

public interface PasswordNotifier {

    void send(final UserResult user, final String rawPassword);

}