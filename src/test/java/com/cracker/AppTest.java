package com.cracker;

import java.util.ArrayList;
import java.util.List;

public class AppTest {

    public static void main(String[] args) {
        List<Integer>readings = generateHopperReadings(1000L);
        System.out.println(readings);
    }

    public static List<Integer> generateHopperReadings(long seed) {
        Random rng = new Random(seed);
        List<Integer> readings = new ArrayList<>(16);

        for (int i = 0; i < 16; i++) {
            readings.add(rng.nextIntPowerOf2(16));
        }

        return readings;
    }
}
