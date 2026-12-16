package com.zhurakv.gym_crm.services.notifier.impl;

import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.services.notifier.PasswordNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LoggingPasswordNotifier implements PasswordNotifier {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingPasswordNotifier.class);

    @Override
    public void send(final UserResult user, final String rawPassword) {
        LOGGER.info("Initial password issued for user '{}' (delivery not implemented)", user.username());
    }

}