
package com.zhurakv.gym_crm.infrastructure.repositories.in_memory;

import com.zhurakv.gym_crm.core.models.entities.account.Account;
import com.zhurakv.gym_crm.core.models.entities.account.EmailAccount;
import com.zhurakv.gym_crm.core.models.entities.account.OAuthAccount;
import com.zhurakv.gym_crm.core.models.entities.account.PasswordAccount;
import com.zhurakv.gym_crm.core.models.entities.employee.Employee;
import com.zhurakv.gym_crm.core.models.entities.membership_plan.LimitedMembershipPlan;
import com.zhurakv.gym_crm.core.models.entities.permission.Permission;
import com.zhurakv.gym_crm.core.models.entities.profile.Profile;
import com.zhurakv.gym_crm.core.models.entities.role.Role;
import com.zhurakv.gym_crm.core.models.entities.trainee.Trainee;
import com.zhurakv.gym_crm.core.models.entities.trainer.Audience;
import com.zhurakv.gym_crm.core.models.entities.trainer.Specialization;
import com.zhurakv.gym_crm.core.models.entities.trainer.Trainer;
import com.zhurakv.gym_crm.core.models.entities.training.Training;
import com.zhurakv.gym_crm.core.models.entities.user.User;
import com.zhurakv.gym_crm.core.models.money.Money;
import com.zhurakv.gym_crm.core.models.salary.Salary;
import com.zhurakv.gym_crm.core.models.salary.SalaryPeriod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Set;

/**
 * Factory of domain entities used by repository tests.
 */
public final class EntityFixtures {

    private static final Currency UAH = Currency.getInstance("UAH");
    private static final Currency USD = Currency.getInstance("USD");

    private EntityFixtures() {
    }

    public static User user(final long id) {
        return new User(id, User.UserStatus.ACTIVE, Set.of());
    }

    public static Employee employee(final long id) {
        return employee(id, user(id));
    }

    public static Employee employee(final long id, final User user) {
        return new Employee(
                id,
                user,
                Set.of(),
                new Salary(
                        Money.of(BigDecimal.valueOf(1000), UAH),
                        SalaryPeriod.MONTHLY
                )
        );
    }

    public static Trainer trainer(final long id) {
        return trainer(id, Set.of(Specialization.YOGA), Set.of(Audience.WOMEN));
    }

    public static Trainer trainer(
            final long id,
            final Set<Specialization> specializations,
            final Set<Audience> audiences
    ) {
        return new Trainer(
                id,
                employee(id),
                specializations,
                audiences,
                Money.of(BigDecimal.valueOf(20), UAH)
        );
    }

    public static Training training(final long id, final Trainee trainee) {
        final Instant startedAt = Instant.parse("2025-01-01T10:00:00Z");
        return training(id, trainer(id), trainee, startedAt, startedAt.plusSeconds(3600));
    }

    public static Training training(
            final long id,
            final Trainer trainer,
            final Trainee trainee,
            final Instant startedAt,
            final Instant finishedAt
    ) {
        return new Training(
                id,
                trainer,
                trainee,
                "training-" + id,
                Specialization.YOGA,
                startedAt,
                finishedAt
        );
    }

    public static Permission permission(final long id) {
        return permission(id, "service-" + id, "action-" + id);
    }

    public static Permission permission(final long id, final String service, final String action) {
        return new Permission(id, service, action);
    }

    public static Role role(final long id) {
        return role(id, "role-" + id, Set.of());
    }

    public static Role role(final long id, final String name, final Set<Permission> permissions) {
        return new Role(id, name, permissions);
    }

    public static Profile profile(final long id) {
        return profile(id, user(id));
    }

    public static Profile profile(final long id, final User user) {
        return new Profile(id, user, "First", "Last", null, LocalDate.of(1990, 1, 1), null, null);
    }

    public static Account account(final long id) {
        return account(id, "provider-" + id, user(id));
    }

    public static Account account(final long id, final String providerId, final User user) {
        return new Account(id, providerId, true, user);
    }

    public static EmailAccount emailAccount(final long id) {
        return emailAccount(id, "user" + id + "@gym.com", user(id));
    }

    public static EmailAccount emailAccount(final long id, final String email, final User user) {
        return new EmailAccount(id, account(id, email, user));
    }

    public static PasswordAccount passwordAccount(final long id) {
        return passwordAccount(id, "login-" + id, user(id));
    }

    public static PasswordAccount passwordAccount(final long id, final String login, final User user) {
        return new PasswordAccount(id, account(id, login, user), "hashed-password");
    }

    public static OAuthAccount oAuthAccount(final long id) {
        return oAuthAccount(id, "subject-" + id, "https://issuer.example", user(id));
    }

    public static OAuthAccount oAuthAccount(
            final long id,
            final String subject,
            final String issuer,
            final User user
    ) {
        return new OAuthAccount(id, account(id, subject, user), issuer);
    }

}
