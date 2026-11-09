package com.zhurakv.gym_crm.core.repositories.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryWriter;

public interface UserRepositoryWriter<U extends User> extends RepositoryWriter<Long, U> {
}
