package com.backend.travelgo.entity.enums;

import lombok.Getter;

@Getter
public enum AccountStatus {
    ACTIVE(2, "hoạt động"),
    INACTIVE(1, "khóa");

    private final int value;
    private final String description;

    AccountStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static AccountStatus fromValue(int value) {
        for (AccountStatus status : AccountStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown value for ActiveStatus: " + value);
    }
}
