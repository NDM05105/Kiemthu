package com.backend.travelgo.entity.enums;

import lombok.Getter;

@Getter
public enum ItemStatus {
    HIDDEN(0, "Ẩn"),
    VISIBLE(1, "Hiện"),
    ONGOING(2, "Đang đi");

    private final int value;
    private final String description;

    ItemStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ItemStatus fromValue(int value) {
        for (ItemStatus status : ItemStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown value for ItemStatus: " + value);
    }
}