package com.oreamo.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum DataStatus implements ValueEnum {
    ENABLED("ENABLED"),
    ARCHIVED("ARCHIVED"),
    DELETED("DELETED");

    private final String value;

    public static DataStatus ofValue(String value) {
        return ValueEnum.ofValue(DataStatus.class, value);
    }

    public boolean isEnabled() {
        return this.equals(ENABLED);
    }

    public boolean isArchived() {
        return this.equals(ARCHIVED);
    }

    public boolean isDeleted() {
        return this.equals(DELETED);
    }
}
