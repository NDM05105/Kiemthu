package com.backend.travelgo.entity.enums;

import lombok.Getter;

@Getter
public enum OrderStatus {
    WAITING(0, "Đợi đi"),
    GOING(1, "Đang đi"),
    DONE(2, "Đã đi"),
    CANCELED(3, "Hủy");

    private final int value;
    private final String description;

    OrderStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static OrderStatus fromValue(int value) {
        for (OrderStatus status : OrderStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown value for OrderStatus: " + value);
    }
}