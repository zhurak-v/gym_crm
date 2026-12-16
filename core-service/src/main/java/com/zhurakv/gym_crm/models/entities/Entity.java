package com.zhurakv.gym_crm.models.entities;

import com.zhurakv.gym_crm.models.auditable.Auditable;
import com.zhurakv.gym_crm.models.identifiable.Identifiable;
import com.zhurakv.gym_crm.models.record.RecordStateful;

import java.io.Serializable;

public interface Entity<ID extends Serializable> extends Identifiable<ID>, Auditable, RecordStateful {
}
