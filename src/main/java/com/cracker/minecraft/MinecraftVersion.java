package com.cracker.minecraft;

public enum MinecraftVersion {

    V1_5("1.5.1-1.5.2"),
    V1_6("1.6.1-1.6.4"),
    V1_7_ONE("1.7.2-1.7.4"),
    V1_7_TWO("1.7.5-1.7.10"),
    V1_8("1.8-1.8.9");

    private final String range;

    MinecraftVersion(String range) {
        this.range = range;
    }

    public String range() {
        return range;
    }

    @Override
    public String toString() {
        return range;
    }
}