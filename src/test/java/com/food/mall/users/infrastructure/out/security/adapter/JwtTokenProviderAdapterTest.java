package com.food.mall.users.infrastructure.out.security;

import com.food.mall.users.domain.model.Role;
import com.food.mall.users.domain.model.UserModel;
import com.food.mall.users.domain.model.builder.RoleModelTestBuilder;
import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
import com.food.mall.users.infrastructure.configuration.properties.JwtProperties;
import com.food.mall.users.infrastructure.configuration.security.JwtConfig;
import com.food.mall.users.infrastructure.out.security.adapter.JwtTokenProviderAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidationException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenProviderAdapterTest {

    private static final String SECRET = "qwPImPaYOtHAUFBQO1PIoTP8C9yLrRIXIdJE7UZqe0s=";
    private static final String OTHER_SECRET = "Zm9vYmFyYmF6cXV4MTIzNDU2Nzg5MDEyMzQ1Njc4OTA=";
    private static final long EXPIRATION_MINUTES = 60;
    private static final long HOURS_SINCE_EXPIRED_TOKEN = 2;
    private static final Long USER_ID = 7L;
    private static final Long UNKNOWN_ROLE_KEY = 99L;
    private static final String ISSUER = "food_mall_users";
    private static final String ISSUER_CLAIM = "iss";
    private static final String ROLE_CLAIM = "role";
    private static final String EMAIL_CLAIM = "email";
    private static final String ALGORITHM_HEADER = "alg";
    private static final String HS256 = "HS256";

    private static final JwtConfig JWT_CONFIG = new JwtConfig();
    private static final JwtProperties JWT_PROPERTIES = new JwtProperties(SECRET, EXPIRATION_MINUTES);
    private static final JwtEncoder JWT_ENCODER = JWT_CONFIG.jwtEncoder(JWT_CONFIG.jwtSecretKey(JWT_PROPERTIES));
    private static final JwtDecoder JWT_DECODER = JWT_CONFIG.jwtDecoder(JWT_CONFIG.jwtSecretKey(JWT_PROPERTIES));

    // "now" is fixed per test so iat/exp can be asserted exactly; the decoder still validates exp against the real time
    private final Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    private final UserModel owner = UserModelTestBuilder.anOwner().withId(USER_ID).build();
    private final JwtTokenProviderAdapter adapter = adapterAt(JWT_ENCODER, JWT_PROPERTIES, now);

    @Test
    void generateTokenShouldContainUserIdEmailAndIssuer() {
        Jwt jwt = JWT_DECODER.decode(adapter.generateToken(owner));

        assertEquals(String.valueOf(USER_ID), jwt.getSubject());
        assertEquals(owner.getEmail(), jwt.getClaimAsString(EMAIL_CLAIM));
        assertEquals(ISSUER, jwt.getClaimAsString(ISSUER_CLAIM));
    }

    @Test
    void generateTokenShouldExpireAfterConfiguredMinutes() {
        Jwt jwt = JWT_DECODER.decode(adapter.generateToken(owner));

        assertEquals(now, jwt.getIssuedAt());
        assertEquals(now.plus(EXPIRATION_MINUTES, ChronoUnit.MINUTES), jwt.getExpiresAt());
    }

    @Test
    void generateTokenShouldBeSignedWithHs256() {
        Jwt jwt = JWT_DECODER.decode(adapter.generateToken(owner));

        assertEquals(HS256, String.valueOf(jwt.getHeaders().get(ALGORITHM_HEADER)));
    }

    static Stream<Arguments> usersByRole() {
        return Stream.of(
                Arguments.of(UserModelTestBuilder.anAdministrator().withId(USER_ID).build(), Role.ADMINISTRATOR),
                Arguments.of(UserModelTestBuilder.anOwner().withId(USER_ID).build(), Role.OWNER),
                Arguments.of(UserModelTestBuilder.anEmployee().withId(USER_ID).build(), Role.EMPLOYEE),
                Arguments.of(UserModelTestBuilder.aClient().withId(USER_ID).build(), Role.CLIENT));
    }

    @ParameterizedTest
    @MethodSource("usersByRole")
    void generateTokenShouldPutEnumRoleNameInRoleClaim(UserModel user, Role expectedRole) {
        Jwt jwt = JWT_DECODER.decode(adapter.generateToken(user));

        // enum name, not the Spanish DB name ("propietario")
        assertEquals(expectedRole.name(), jwt.getClaimAsString(ROLE_CLAIM));
    }

    @Test
    void generateTokenShouldThrowWhenRoleIdIsUnknown() {
        UserModel user = UserModelTestBuilder.aUser()
                .withId(USER_ID)
                .withRole(RoleModelTestBuilder.aRole().withId(UNKNOWN_ROLE_KEY).build())
                .build();

        assertThrows(IllegalArgumentException.class, () -> adapter.generateToken(user));
    }

    @Test
    void decoderShouldRejectTokenSignedWithAnotherKey() {
        JwtProperties otherProperties = new JwtProperties(OTHER_SECRET, EXPIRATION_MINUTES);
        JwtEncoder otherEncoder = JWT_CONFIG.jwtEncoder(JWT_CONFIG.jwtSecretKey(otherProperties));
        String foreignToken = adapterAt(otherEncoder, otherProperties, now).generateToken(owner);

        assertThrows(BadJwtException.class, () -> JWT_DECODER.decode(foreignToken));
    }

    @Test
    void decoderShouldRejectExpiredToken() {
        // issued two hours ago with a 60 minute lifetime
        Instant issuedAt = now.minus(HOURS_SINCE_EXPIRED_TOKEN, ChronoUnit.HOURS);
        String expiredToken = adapterAt(JWT_ENCODER, JWT_PROPERTIES, issuedAt).generateToken(owner);

        assertThrows(JwtValidationException.class, () -> JWT_DECODER.decode(expiredToken));
    }

    private static JwtTokenProviderAdapter adapterAt(JwtEncoder encoder, JwtProperties properties, Instant instant) {
        return new JwtTokenProviderAdapter(encoder, properties, Clock.fixed(instant, ZoneOffset.UTC));
    }
}