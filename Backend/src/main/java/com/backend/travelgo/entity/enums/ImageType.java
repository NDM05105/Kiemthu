package com.backend.travelgo.entity.enums;

import lombok.Getter;

@Getter
public enum ImageType {
    BANNER(0, "Ảnh banner"),
    AVATAR(1, "Ảnh đại diện"),
    CATEGORY_ICON(2, "Ảnh icon tại category"),
    TOUR_IMAGE(3, "Ảnh tour"),
    GUIDE_AVATAR(4, "Ảnh đại diện hướng dẫn viên"),;

    private final int value;
    private final String description;

    ImageType(int value, String description) {
        this.value = value;
        this.description = description;
    }

    public static ImageType fromValue(int value) {
        for (ImageType type : ImageType.values()) {
            if (type.getValue() == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown value for ImageType: " + value);
    }
}