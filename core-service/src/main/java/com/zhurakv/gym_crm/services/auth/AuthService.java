package com.zhurakv.gym_crm.services.auth;

import com.zhurakv.gym_crm.models.dtos.auth.*;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import jakarta.validation.constraints.NotNull;

public interface AuthService {

    @NotNull
    CredentialsResult register(@NotNull final RegisterTraineeDto dto);

    @NotNull
    CredentialsResult register(@NotNull final RegisterTrainerDto dto);

    @NotNull
    UserResult authenticate(@NotNull final LoginDto dto);

    @NotNull
    AuthResult login(@NotNull final LoginDto dto);

    @NotNull
    AuthResult refresh(@NotNull final String refreshToken);

    void logout(@NotNull final String accessToken);

    void changePassword(@NotNull final ChangePasswordDto dto);

}