package com.zhurakv.gym_crm.repositories.user.impl.jpa;

import com.zhurakv.gym_crm.models.entities.user.User;
import com.zhurakv.gym_crm.models.pagination.Pagination;
import com.zhurakv.gym_crm.repositories.impl.jpa.JpaRepositoryReader;
import com.zhurakv.gym_crm.repositories.user.UserRepositoryReader;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Primary
@Repository
public class JpaUserRepositoryReader
        extends JpaRepositoryReader<Long, User>
        implements UserRepositoryReader {

    private static final String FIRST_NAME_ATTRIBUTE = "firstName";
    private static final String LAST_NAME_ATTRIBUTE = "lastName";
    private static final String USERNAME_ATTRIBUTE = "username";

    public JpaUserRepositoryReader(final EntityManager entityManager) {
        super(Long.class, User.class, entityManager);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByFullName(
            final String firstName,
            final String lastName,
            final Pagination pagination,
            final Comparator<? super User> filter
    ) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<User> query = builder.createQuery(this.entityType());
        final Root<User> root = query.from(this.entityType());

        query.select(root)
                .where(
                        builder.equal(root.get(FIRST_NAME_ATTRIBUTE), firstName),
                        builder.equal(root.get(LAST_NAME_ATTRIBUTE), lastName)
                )
                .orderBy(
                        builder.asc(root.get(CREATED_AT_ATTRIBUTE)),
                        builder.asc(root.get(ID_ATTRIBUTE))
                );

        return this.entityManager().createQuery(query).getResultList()
                .stream()
                .sorted(filter)
                .skip(pagination.offset())
                .limit(pagination.length())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(final String username) {
        final CriteriaBuilder builder = this.entityManager().getCriteriaBuilder();
        final CriteriaQuery<User> query = builder.createQuery(this.entityType());
        final Root<User> root = query.from(this.entityType());

        query.select(root)
                .where(builder.equal(root.get(USERNAME_ATTRIBUTE), username));

        return this.entityManager().createQuery(query)
                .getResultList()
                .stream()
                .findFirst();
    }

}