package com.zhurakv.gym_crm.services.auth.impl;

import com.zhurakv.gym_crm.models.auth.Token;
import com.zhurakv.gym_crm.models.auth.TokenSubject;
import com.zhurakv.gym_crm.models.auth.TokenType;
import com.zhurakv.gym_crm.models.exceptions.UnauthorizedException;
import com.zhurakv.gym_crm.services.generator.id.IdentifierGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultTokenServiceTest {

    private static final Instant ISSUED_AT = Instant.parse("2025-01-01T10:00:00Z");

    @Mock
    private IdentifierGenerator<Long> identifierGenerator;
    @Mock
    private JwtEncoder jwtEncoder;
    @Mock
    private JwtDecoder jwtDecoder;

    private DefaultTokenService service;

    @BeforeEach
    void setUp() {
        this.service = new DefaultTokenService(
                this.identifierGenerator,
                this.jwtEncoder,
                this.jwtDecoder,
                "PT15M",
                "P7D"
        );
    }

    @Test
    void generateEncodesAccessTokenWithExpectedClaimsAndAccessLifetime() {
        // Arrange
        final TokenSubject subject = new TokenSubject(7L, 100L, ISSUED_AT);
        final Jwt encodedJwt = jwt("encoded-access", "42", 100L, TokenType.ACCESS,
                ISSUED_AT.plus(Duration.ofMinutes(15)));
        when(this.identifierGenerator.generate()).thenReturn(42L);
        when(this.jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(encodedJwt);

        // Act
        final String tokenValue = this.service.generate(subject, TokenType.ACCESS);

        // Assert
        final ArgumentCaptor<JwtEncoderParameters> params = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(this.jwtEncoder).encode(params.capture());
        final JwtClaimsSet claims = params.getValue().getClaims();
        assertEquals("encoded-access", tokenValue);
        assertEquals(MacAlgorithm.HS256, params.getValue().getJwsHeader().getAlgorithm());
        assertEquals("42", claims.getId());
        assertEquals("7", claims.getSubject());
        assertEquals(ISSUED_AT, claims.getIssuedAt());
        assertEquals(ISSUED_AT.plus(Duration.ofMinutes(15)), claims.getExpiresAt());
        assertEquals(100L, claims.<Long>getClaim("sid"));
        assertEquals("ACCESS", claims.getClaimAsString("typ"));
    }

    @Test
    void generateEncodesRefreshTokenWithRefreshLifetime() {
        // Arrange
        final TokenSubject subject = new TokenSubject(7L, 100L, ISSUED_AT);
        final Jwt encodedJwt = jwt("encoded-refresh", "43", 100L, TokenType.REFRESH,
                ISSUED_AT.plus(Duration.ofDays(7)));
        when(this.identifierGenerator.generate()).thenReturn(43L);
        when(this.jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(encodedJwt);

        // Act
        final String tokenValue = this.service.generate(subject, TokenType.REFRESH);

        // Assert
        final ArgumentCaptor<JwtEncoderParameters> params = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(this.jwtEncoder).encode(params.capture());
        final JwtClaimsSet claims = params.getValue().getClaims();
        assertEquals("encoded-refresh", tokenValue);
        assertEquals(ISSUED_AT.plus(Duration.ofDays(7)), claims.getExpiresAt());
        assertEquals("REFRESH", claims.getClaimAsString("typ"));
    }

    @Test
    void parseReturnsTokenWhenJwtIsValidAndTypeMatches() {
        // Arrange
        final Instant expiresAt = ISSUED_AT.plus(Duration.ofMinutes(15));
        final Jwt jwt = jwt("valid-token", "42", 100L, TokenType.ACCESS, expiresAt);
        when(this.jwtDecoder.decode("valid-token")).thenReturn(jwt);

        // Act
        final Token parsed = this.service.parse("valid-token", TokenType.ACCESS);

        // Assert
        assertEquals(42L, parsed.id());
        assertEquals(100L, parsed.sessionId());
        assertEquals(ISSUED_AT, parsed.issuedAt());
        assertEquals(expiresAt, parsed.expiresAt());
    }

    @Test
    void parseThrowsUnauthorizedWhenJwtDecodingFails() {
        // Arrange
        when(this.jwtDecoder.decode("invalid-token")).thenThrow(new BadJwtException("bad jwt"));

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.parse("invalid-token", TokenType.ACCESS)
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Invalid token", exception.getMessage());
    }

    @Test
    void parseThrowsUnauthorizedWhenTokenTypeDoesNotMatchExpectedType() {
        // Arrange
        final Jwt jwt = jwt("refresh-token", "42", 100L, TokenType.REFRESH,
                ISSUED_AT.plus(Duration.ofDays(7)));
        when(this.jwtDecoder.decode("refresh-token")).thenReturn(jwt);

        // Act
        final UnauthorizedException exception = assertThrows(
                UnauthorizedException.class,
                () -> this.service.parse("refresh-token", TokenType.ACCESS)
        );

        // Assert
        assertEquals("UNAUTHORIZED", exception.code());
        assertEquals("Unexpected token type", exception.getMessage());
    }

    private static Jwt jwt(
            final String tokenValue,
            final String id,
            final Long sessionId,
            final TokenType type,
            final Instant expiresAt
    ) {
        return Jwt.withTokenValue(tokenValue)
                .header("alg", "HS256")
                .jti(id)
                .subject("7")
                .issuedAt(ISSUED_AT)
                .expiresAt(expiresAt)
                .claim("sid", sessionId)
                .claim("typ", type.name())
                .build();
    }

}
