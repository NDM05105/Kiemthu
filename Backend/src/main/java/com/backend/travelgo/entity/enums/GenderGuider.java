package com.backend.travelgo.entity.enums;

public enum GenderGuider {
    NAM("Nam"),
    NU("Nữ"),
    KHAC("Khác");

    private final String description;

    GenderGuider(String description) {
        this.description = description;
    }
}