package com.backend.travelgo.entity.enums;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults( level = AccessLevel.PRIVATE)
public enum AccountRole {
    ADMIN,
    USER
}