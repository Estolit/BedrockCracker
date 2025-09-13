package com.cracker;

public final class Random {
    private static final long MASK = (1L << 48) - 1;
    private long seed;

    public Random() { }

    public Random(long seed) {
        setSeed(seed);
    }

    public long getSeed() {
        return seed;
    }

    public void setSeed(long seed) {
        this.seed = seed ^ 0x5deece66dL;
    }

    protected int next(int bits) {
        return (int) ((seed = (seed * 0x5deece66dL + 0xb) & MASK) >>> (48 - bits));
    }

    public int nextIntPowerOf2(int bound) {
        return (int)(((long) bound * next(31)) >> 31);
    }

    public int nextIntNonPowerOf2(int bound) {
        int bits, val;
        do {
            bits = next(31);
            val = bits % bound;
        } while (bits - val + (bound - 1) < 0);
        return val;
    }

    public void skip() {
        seed = (seed * 0x5deece66dL + 0xb) & MASK;
    }

    public void skipSteps(long steps) {
        for (int i = 0; i < steps; i++) {
            this.skip();
        }
    }

    public void skipN(long n) {
        skipSteps(n);
    }
}