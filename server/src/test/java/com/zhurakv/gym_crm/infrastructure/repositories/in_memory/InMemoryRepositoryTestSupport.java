package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.Entity;
import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.MembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.pagination.Pagination;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;

/**
 * Base class for in-memory repository tests.
 * <p>
 * In-memory storages are global (one per entity type, shared by all repository instances),
 * so every storage is cleared before and after each test to keep tests independent.
 */
public abstract class InMemoryRepositoryTestSupport {

    private static final List<Class<? extends Entity<Long>>> ENTITY_TYPES = List.of(
            User.class,
            Employee.class,
            Trainer.class,
            Trainee.class,
            Training.class,
            Account.class,
            EmailAccount.class,
            PasswordAccount.class,
            OAuthAccount.class,
            Role.class,
            Permission.class,
            Profile.class,
            MembershipPlan.class,
            LimitedMembershipPlan.class
    );

    private static final InMemoryRepository<Long, User> STORAGE_ACCESSOR =
            new InMemoryRepository<>(Long.class, User.class) {
            };

    private record Page(long offset, int length) implements Pagination {
    }

    @BeforeEach
    void clearStoragesBeforeEach() {
        clearStorages();
    }

    @AfterEach
    void clearStoragesAfterEach() {
        clearStorages();
    }

    protected static Pagination page(final long offset, final int length) {
        return new Page(offset, length);
    }

    protected static Pagination all() {
        return page(0, Integer.MAX_VALUE);
    }

    private static void clearStorages() {
        ENTITY_TYPES.forEach(InMemoryRepositoryTestSupport::clearStorage);
    }

    private static <E extends Entity<Long>> void clearStorage(final Class<E> entityType) {
        STORAGE_ACCESSOR.storage(entityType).clear();
    }

}
