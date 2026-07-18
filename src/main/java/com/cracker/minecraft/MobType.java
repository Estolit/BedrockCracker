package com.cracker.minecraft;

public enum MobType {

    HOSTILE("hostile"),
    PASSIVE("passive"),
    AMBIENT("ambient"),
    WATER("water");

    private final String name;

    MobType(String name) {
        this.name = name;
    }

    public String id() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}