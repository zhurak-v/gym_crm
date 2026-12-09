package com.zhurakv.gym_crm.core.models.entities;

import com.zhurakv.gym_crm.core.models.auditable.Auditable;
import com.zhurakv.gym_crm.core.models.identifiable.Identifiable;
import com.zhurakv.gym_crm.core.models.record.RecordState;
import com.zhurakv.gym_crm.core.models.record.RecordStateful;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;

public interface Entity<ID extends Serializable> extends Identifiable<ID>, Auditable, RecordStateful {
}
