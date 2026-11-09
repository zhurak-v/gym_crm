package com.zhurakv.gym_crm.core.repositories.user;

import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.repositories.RepositoryReader;

public interface UserRepositoryReader<U extends User> extends RepositoryReader<Long, U> {



}