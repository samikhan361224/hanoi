package com.hanoi.model;

public enum Difficulty {
    EASY(5),
    MEDIUM(6),
    HARD(7);

    private final int disks;

    Difficulty(int disks) {
        this.disks = disks;
    }

    public int getDisks() {
        return disks;
    }
}