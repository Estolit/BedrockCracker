package com.cracker;

import java.util.List;

import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;
import com.seedfinding.latticg.util.Rand;

public class Cracker {

    public static LCG lcg = LCG.JAVA;
    
    public static long cracked;

    public static void crackSeed(List<Integer> readings) {
        DynamicProgram dp = DynamicProgram.create(lcg);

        for (int reading : readings) {
            dp.add(JavaCalls.nextInt(16).equalTo(reading));
        }

        long crackedSeed = dp.reverse().findFirst().orElseThrow(() -> new RuntimeException("No seed found"));
        System.out.println("seed is: " + crackedSeed);
        cracked = crackedSeed;
    }
}