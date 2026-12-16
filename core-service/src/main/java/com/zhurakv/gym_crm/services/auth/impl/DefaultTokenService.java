package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.auth.Token;
import com.zhurakv.gym_crm.models.auth.TokenSubject;
import com.zhurakv.gym_crm.models.auth.TokenType;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.services.auth.TokenService;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class DefaultTokenService implements TokenService {

    private static final MacAlgorithm ALGORITHM = MacAlgorithm.HS256;
    private static final String SESSION_CLAIM = "sid";
    private static final String TYPE_CLAIM = "typ";

    private final IdentifierGenerator<Long> identifierGenerator;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    private final Duration accessTokenLifetime;
    private final Duration refreshTokenLifetime;

    @Autowired
    public DefaultTokenService(
            final IdentifierGenerator<Long> identifierGenerator,
            final JwtEncoder jwtEncoder,
            final JwtDecoder jwtDecoder,
            @Value("${app.auth.token.lifetime.access}") final String accessTokenLifetime,
            @Value("${app.auth.token.lifetime.refresh}") final String refreshTokenLifetime
    ) {
        this.identifierGenerator = identifierGenerator;
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = jwtDecoder;
        this.accessTokenLifetime = Duration.parse(accessTokenLifetime);
        this.refreshTokenLifetime = Duration.parse(refreshTokenLifetime);
    }

    @Override
    public String generate(final TokenSubject subject, final TokenType type) {
        final JwtClaimsSet claims = JwtClaimsSet.builder()
                .id(this.identifierGenerator.generate().toString())
                .subject(subject.userId().toString())
                .issuedAt(subject.issuedAt())
                .expiresAt(subject.issuedAt().plus(this.lifetime(type)))
                .claim(SESSION_CLAIM, subject.sessionId())
                .claim(TYPE_CLAIM, type.name())
                .build();
        final JwsHeader header = JwsHeader.with(ALGORITHM).build();
        return this.jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Override
    public Token parse(final String token, final TokenType expectedType) {
        final Jwt jwt;
        try {
            jwt = this.jwtDecoder.decode(token);
        } catch (final JwtException exception) {
            throw new UnauthorizedException("Invalid token");
        }
        if (!expectedType.name().equals(jwt.getClaimAsString(TYPE_CLAIM))) {
            throw new UnauthorizedException("Unexpected token type");
        }
        return new Token(
                Long.valueOf(jwt.getId()),
                Long.valueOf(jwt.getClaimAsString(SESSION_CLAIM)),
                jwt.getIssuedAt(),
                jwt.getExpiresAt()
        );
    }

    private Duration lifetime(final TokenType type) {
        return switch (type) {
            case ACCESS -> this.accessTokenLifetime;
            case REFRESH -> this.refreshTokenLifetime;
        };
    }

}