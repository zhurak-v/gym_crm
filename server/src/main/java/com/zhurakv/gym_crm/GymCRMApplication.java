package com.zhurakv.gym_crm;

import com.zhurakv.gym_crm.infrastructure.services.application.ApplicationRunner;

public class GymCRMApplication {

    public static void main(final String[] args) {
        ApplicationRunner.run(args, GymCRMApplication.class);
    }

}
