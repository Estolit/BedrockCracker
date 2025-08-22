package com.cracker;

import java.util.stream.LongStream;

import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;

public class App {
    public static void main(String[] args) {
        LongStream longStream=DynamicProgram.create(LCG.JAVA)
            .add(JavaCalls.nextInt(5).equalTo(0))
            .add(JavaCalls.nextInt(16).equalTo(0))
            .add(JavaCalls.nextInt(16).equalTo(0))
            .add(JavaCalls.nextInt(32).equalTo(0))
            .reverse();
        longStream.forEach(System.out::println);
    }
}