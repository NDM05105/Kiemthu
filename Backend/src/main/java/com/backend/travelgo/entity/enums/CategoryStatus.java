package com.backend.travelgo.entity.enums;

import lombok.Getter;

@Getter
public enum CategoryStatus {
    HIDDEN(0, "Ẩn"),
    ACTIVE(1, "Hoạt động");

    private final int value;
    private final String description;

    CategoryStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static CategoryStatus fromValue(int value) {
        for (CategoryStatus status : CategoryStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown value for ActiveStatus: " + value);
    }
}