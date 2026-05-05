package com.backend.travelgo.entity.enums;

import lombok.Getter;

@Getter
public enum ContentStatus {
    PUBLISHED(0, "Đã xuất bản"),
    DRAFT(1, "Nháp"),
    HIDDEN(2, "Ẩn");

    private final int value;
    private final String description;

    ContentStatus(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ContentStatus fromValue(int value) {
        for (ContentStatus status : ContentStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown value for ContentStatus: " + value);
    }
}