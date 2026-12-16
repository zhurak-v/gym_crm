package com.zhurakv.gym_crm.configurations.jwt;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
public class JwtConfiguration {

    private static final MacAlgorithm ALGORITHM = MacAlgorithm.HS256;
    private static final String SECRET_KEY_ALGORITHM = "HmacSHA256";
    private static final java.nio.charset.Charset SECRET_ENCODING = StandardCharsets.UTF_8;

    private final String secret;

    public JwtConfiguration(
            @Value("${app.auth.token.secret}") final String secret
    ) {
        this.secret = secret;
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(
                new ImmutableSecret<>(this.secretKey().getEncoded())
        );
    }

    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withSecretKey(this.secretKey())
                .macAlgorithm(ALGORITHM)
                .build();
    }

    private SecretKey secretKey() {
        return new SecretKeySpec(
                this.secret.getBytes(SECRET_ENCODING),
                SECRET_KEY_ALGORITHM
        );
    }

}