package com.food.mall.users.infrastructure.out.security.adapter;

import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.spi.security.ITokenProviderPort;
import com.food.mall.users.infrastructure.configuration.properties.JwtProperties;
import com.food.mall.users.infrastructure.configuration.security.JwtSigningAlgorithm;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class JwtTokenProviderAdapter implements ITokenProviderPort {

    public static final String ROLE_CLAIM = "role";
    private static final String EMAIL_CLAIM = "email";
    private static final String ISSUER = "food_mall_users";

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;
    private final Clock clock;

    @Override
    public String generateToken(UserModel user) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(user.getId()))
                .issuedAt(now)
                .expiresAt(now.plus(jwtProperties.expirationMinutes(), ChronoUnit.MINUTES))
                .claim(EMAIL_CLAIM, user.getEmail())
                // enum name (OWNER, EMPLOYEE...) so role checks do not depend on DB names
                .claim(ROLE_CLAIM, Role.fromKey(user.getRole().getId()).name())
                .build();
        JwsHeader header = JwsHeader.with(JwtSigningAlgorithm.ALGORITHM).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}