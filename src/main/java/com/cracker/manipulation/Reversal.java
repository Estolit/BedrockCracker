package com.cracker.manipulation;

import com.cracker.exception.AppException;
import com.cracker.translation.DialogKey;
import com.cracker.translation.OperationKey;
import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;

import java.util.List;

public class Reversal {

  public static final LCG lcg = LCG.JAVA;

  public static final int HOPPERS = 16;
  public static final int INVENTORIES_ABOVE_HOPPER = 16;

  private long reversedSeed;

  public long getReversedSeed() {
    return reversedSeed;
  }

  private List<Integer> readings;

  public Reversal(List<Integer> readings) {

    this.readings = readings;
  }

  public void reverseSeed() throws AppException {

    DynamicProgram dp = DynamicProgram.create(lcg);

    for (int index = 0; index < HOPPERS; index++) {
      dp.add(JavaCalls.nextInt(INVENTORIES_ABOVE_HOPPER).equalTo(readings.get(index)));
    }

    reversedSeed = dp.reverse().findFirst().orElseThrow(() -> new AppException(
    		OperationKey.REVERSAL,
    		DialogKey.REVERSAL_FAILURE
    	));
  }
}