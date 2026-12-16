package com.zhurakv.gym_crm.models.identifiable;

import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public interface Identifiable<ID extends Serializable> {

    @NotNull
    ID id();

}
