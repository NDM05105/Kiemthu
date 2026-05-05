package com.backend.travelgo.entity.enums;

import lombok.Getter;

@Getter
public enum GenderEmployee {
    NAM("Nam"),
    NU("Nữ"),
    KHAC("Khác");

    private final String description;

    GenderEmployee(String description) {
        this.description = description;
    }
}