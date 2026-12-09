package com.food.mall.users.domain.commonutil;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DateUtilTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 4);
    private static final DateUtil dateUtil = dateUtilAt(TODAY);
    private static final int MIN_ADULT_AGE = 18;

    @Test
    void isAdultShouldReturnTrueForAdult() {
        assertTrue(dateUtil.isAdult(LocalDate.of(1995, 8, 20)));
    }

    @Test
    void isAdultShouldReturnFalseForMinor() {
        assertFalse(dateUtil.isAdult(LocalDate.of(TODAY.minusYears(1).getYear(), 5, 10)));
    }

    @Test
    void isAdultShouldReturnTrueOnEighteenthBirthday() {
        assertTrue(dateUtil.isAdult(TODAY.minusYears(MIN_ADULT_AGE)));
    }

    @Test
    void isAdultShouldReturnFalseOneDayBeforeEighteenthBirthday() {
        assertFalse(dateUtil.isAdult(TODAY.minusYears(MIN_ADULT_AGE).plusDays(1)));
    }

    @Test
    void isAdultShouldReturnFalseWhenBirthdayIsNull() {
        assertFalse(dateUtil.isAdult(null));
    }

    private static DateUtil dateUtilAt(LocalDate date) {
        Clock fixedClock = Clock.fixed(date.atTime(LocalTime.NOON).toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        return new DateUtil(fixedClock);
    }
}
