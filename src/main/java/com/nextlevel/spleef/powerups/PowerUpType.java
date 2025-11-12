package com.nextlevel.spleef.powerups;

public enum PowerUpType {
    DOUBLE_JUMP("Double Jump", "Jump twice in the air!"),
    SPEED("Speed Boost", "Run faster for a short time!"),
    MULTI_BREAK("Multi Break", "Break multiple blocks at once!"),
    FREEZE("Freeze", "Freeze nearby players!");

    private final String displayName;
    private final String description;

    PowerUpType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
