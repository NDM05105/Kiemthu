package com.backend.travelgo.entity.enums;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults( level = AccessLevel.PRIVATE)
public enum Rank {
    BRONZE ("Đồng"),
    SILVER ("Bạc"),
    GOLD ("Vàng"),
    DIAMOND ("Kim cương");
    private String description;
    Rank(String description){ this.description = description; }
}