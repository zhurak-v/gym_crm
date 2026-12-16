package com.zhurakv.gym_crm.services.auth;

import com.zhurakv.gym_crm.models.dtos.auth.*;
import jakarta.validation.constraints.NotNull;

public interface AuthService {

    @NotNull
    AuthResult register(@NotNull final RegisterTraineeDto dto);

    @NotNull
    AuthResult register(@NotNull final RegisterTrainerDto dto);

    @NotNull
    AuthResult login(@NotNull final LoginDto dto);

    @NotNull
    AuthResult refresh(@NotNull final String refreshToken);

    void logout(@NotNull final String accessToken);

    void changePassword(@NotNull final ChangePasswordDto dto);

}