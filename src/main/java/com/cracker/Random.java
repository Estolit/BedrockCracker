package com.cracker;

public final class Random {
	
    private static final long MASK = (1L << 48) - 1;
    private static final long MULTIPLIER = 0x5deece66dL;
    private static final long ADDEND = 0xb;
    private long seed;

    public Random() { }

    public Random(long seed) {
        setSeed(seed);
    }

    public long getSeed() {
        return seed;
    }

    public void setSeed(long seed) {
        this.seed = seed ^ MULTIPLIER;
    }

    protected int next(int bits) {
        return (int) ((seed = (seed * MULTIPLIER + ADDEND) & MASK) >>> (48 - bits));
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
    public double nextDouble() {
        return (((long) next(26) << 27) + next(27)) / (double) (1L << 53);
    }
    public float nextFloat() {
        return next(24) / ((float) (1 << 24));
    }
    public void skip() {
        seed = (seed * MULTIPLIER + ADDEND) & MASK;
    }

    public void skipSteps(long steps) {
        for (int i = 0; i < steps; i++) {
            this.skip();
        }
    }
}