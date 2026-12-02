package com.zhurakv.gym_crm.core.services.hasher;

import jakarta.validation.constraints.NotNull;

public interface Hasher<R, H> {

    @NotNull
    H hash(@NotNull final R raw);

}
