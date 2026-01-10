package com.amway.demo.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UserRole {
    GUEST(0),
    USER(1);

    private final int level;

    public boolean isEqualOrHigherThan(UserRole role) {

        return this.level >= role.level;
    }
}
