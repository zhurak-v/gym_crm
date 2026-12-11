package com.zhurakv.gym_crm.services.generator;

import java.io.Serializable;

public interface Generator<T extends Serializable> {
    T generate();
}
