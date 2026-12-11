package com.zhurakv.gym_crm.repositories.user.impl.in_memory;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.pagination.Pagination;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import com.zhurakv.gym_crm.repositories.impl.in_memory.InMemoryRepositoryReader;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class InMemoryUserRepositoryReader
        extends InMemoryRepositoryReader<Long, User>
        implements UserRepositoryReader {

    public InMemoryUserRepositoryReader() {
        super(Long.class, User.class);
    }

    @Override
    public List<User> findByFullName(
            final String firstName,
            final String lastName,
            final Pagination pagination,
            final Comparator<? super User> sorter
    ) {
        return this.storage().values().stream()
                .filter(user -> user.firstName().equals(firstName)
                        && user.lastName().equals(lastName))
                .sorted(sorter)
                .skip(pagination.offset())
                .limit(pagination.length())
                .toList();
    }

    @Override
    public Optional<User> findByUsername(final String username) {
        return this.storage().values().stream()
                .filter(user -> user.username().equals(username))
                .findFirst();
    }

}