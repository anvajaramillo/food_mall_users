package com.food.mall.users.infrastructure.out.security;

import com.food.mall.users.domain.model.builder.UserModelTestBuilder;
import com.food.mall.users.infrastructure.out.security.adapter.BCryptPasswordEncoderAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class BCryptPasswordEncoderAdapterTest {

    private static final String RAW_PASSWORD = UserModelTestBuilder.RAW_PASSWORD;
    private static final String ENCODED_PASSWORD = UserModelTestBuilder.ENCODED_PASSWORD;
    private static final String WRONG_PASSWORD = "OtraClave456";

    @Nested
    @ExtendWith(MockitoExtension.class)
    class Delegation {

        @Mock
        private PasswordEncoder passwordEncoder;
        @InjectMocks
        private BCryptPasswordEncoderAdapter adapter;

        @Test
        void encodeShouldDelegateToPasswordEncoder() {
            when(passwordEncoder.encode(RAW_PASSWORD)).thenReturn(ENCODED_PASSWORD);

            String result = adapter.encode(RAW_PASSWORD);

            assertEquals(ENCODED_PASSWORD, result);
            verify(passwordEncoder).encode(RAW_PASSWORD);
            verifyNoMoreInteractions(passwordEncoder);
        }

        @Test
        void matchesShouldReturnTrueWhenEncoderMatches() {
            when(passwordEncoder.matches(RAW_PASSWORD, ENCODED_PASSWORD)).thenReturn(true);

            assertTrue(adapter.matches(RAW_PASSWORD, ENCODED_PASSWORD));
            verify(passwordEncoder).matches(RAW_PASSWORD, ENCODED_PASSWORD);
        }

        @Test
        void matchesShouldReturnFalseWhenEncoderDoesNotMatch() {
            when(passwordEncoder.matches(WRONG_PASSWORD, ENCODED_PASSWORD)).thenReturn(false);

            assertFalse(adapter.matches(WRONG_PASSWORD, ENCODED_PASSWORD));
            verify(passwordEncoder).matches(WRONG_PASSWORD, ENCODED_PASSWORD);
        }
    }

    @Nested
    class RealBCrypt {

        private BCryptPasswordEncoderAdapter adapter;

        @BeforeEach
        void setUp() {
            adapter = new BCryptPasswordEncoderAdapter(new BCryptPasswordEncoder());
        }

        @Test
        void encodeShouldProduceBCryptHash() {
            String hash = adapter.encode(RAW_PASSWORD);

            assertNotEquals(RAW_PASSWORD, hash);
            assertTrue(hash.startsWith("$2a$"));
            assertEquals(60, hash.length());
        }

        @Test
        void encodeShouldProduceDifferentHashesForSamePassword() {
            String first = adapter.encode(RAW_PASSWORD);
            String second = adapter.encode(RAW_PASSWORD);

            assertNotEquals(first, second);
        }

        @Test
        void matchesShouldValidateAgainstGeneratedHash() {
            String hash = adapter.encode(RAW_PASSWORD);

            assertTrue(adapter.matches(RAW_PASSWORD, hash));
            assertFalse(adapter.matches(WRONG_PASSWORD, hash));
        }
    }
}
