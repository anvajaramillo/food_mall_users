package com.food.mall.users.domain.commonutil;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;

public class DateUtil {

    private final Clock clock;

    public DateUtil(Clock clock) {
        this.clock = clock;
    }

    private int calculateAge(LocalDate birthday) {
        return Period.between(birthday, LocalDate.now(clock)).getYears();
    }

    public boolean isAdult(LocalDate birthday) {
        return birthday != null && calculateAge(birthday) >= 18;
    }
}
