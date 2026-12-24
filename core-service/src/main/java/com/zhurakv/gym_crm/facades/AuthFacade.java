package com.zhurakv.gym_crm.facades;

import com.zhurakv.gym_crm.controllers.dto.ChangeLoginRequest;
import com.zhurakv.gym_crm.controllers.dto.LoginRequest;
import com.zhurakv.gym_crm.controllers.dto.TraineeRegistrationRequest;
import com.zhurakv.gym_crm.controllers.dto.TrainerRegistrationRequest;
import com.zhurakv.gym_crm.models.dtos.auth.AuthResult;
import com.zhurakv.gym_crm.models.dtos.auth.CredentialsResult;
import com.zhurakv.gym_crm.models.dtos.auth.LoginDto;
import com.zhurakv.gym_crm.models.dtos.auth.RegistrationResult;
import com.zhurakv.gym_crm.models.dtos.user.UserResult;
import com.zhurakv.gym_crm.models.exceptions.ForbiddenException;
import com.zhurakv.gym_crm.services.auth.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthFacade {

    private final AuthService authService;

    @Autowired
    public AuthFacade(final AuthService authService) {
        this.authService = authService;
    }

    public AuthResult login(final LoginRequest request) {
        return this.authService.login(request.toDto());
    }

    public AuthResult refresh(final String refreshToken) {
        return this.authService.refresh(refreshToken);
    }

    public void logout(final String accessToken) {
        this.authService.logout(accessToken);
    }

    public void changePassword(final UserResult user, final ChangeLoginRequest request) {
        if (!user.username().equals(request.username())) {
            throw new ForbiddenException("Cannot change password of another user");
        }
        this.authService.changePassword(request.toDto());
    }

    public RegistrationResult registerTrainee(final TraineeRegistrationRequest request) {
        return this.registerAndLogin(this.authService.register(request.toDto()));
    }

    public RegistrationResult registerTrainer(final TrainerRegistrationRequest request) {
        return this.registerAndLogin(this.authService.register(request.toDto()));
    }

    private RegistrationResult registerAndLogin(final CredentialsResult credentials) {
        final AuthResult tokens = this.authService.login(
                new LoginDto(credentials.username(), credentials.password())
        );
        return new RegistrationResult(credentials, tokens);
    }

}
