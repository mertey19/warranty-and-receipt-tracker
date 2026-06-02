package com.ohmmycode.warrantytracker.model;

public enum ProductCategory {
    ELECTRONICS("Electronics"),
    PHONE("Phone"),
    COMPUTER("Computer"),
    ACCESSORIES("Accessories"),
    HOME_APPLIANCE("Home Appliance"),
    GAMING("Gaming"),
    OTHER("Other");

    private final String displayName;

    ProductCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static ProductCategory fromString(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        for (ProductCategory category : values()) {
            if (category.name().equalsIgnoreCase(value)
                    || category.displayName.equalsIgnoreCase(value)) {
                return category;
            }
        }
        return OTHER;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
