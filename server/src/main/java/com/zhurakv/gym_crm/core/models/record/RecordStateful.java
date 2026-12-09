package com.zhurakv.gym_crm.core.models.record;

import jakarta.validation.constraints.NotNull;

public interface RecordStateful {

    @NotNull
    RecordState state();

    @NotNull
    RecordState setState(final RecordState state);

}
