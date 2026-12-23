package com.cracker.manipulation;

import com.cracker.exception.AppException;
import com.cracker.minecraft.BlockPos;
import com.cracker.minecraft.Minecraft;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.settings.ReversalSettings;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;
import com.seedfinding.latticg.reversal.DynamicProgram;
import com.seedfinding.latticg.reversal.calltype.java.JavaCalls;
import com.seedfinding.latticg.util.LCG;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Reversal {

  public static final LCG lcg = LCG.JAVA;

  public static final int HOPPERS = 16;
  public static final int INVENTORIES_ABOVE_HOPPER = 16;

  private long reversedSeed;

  public long getReversedSeed() {
    return reversedSeed;
  }
  
  private final ReversalSettings settings;
  private final List<Integer> readings;
  
  private final MinecraftVersion version;

  public Reversal(ReversalSettings settings, List<Integer> readings, MinecraftVersion version) {

	this.settings = settings;
    this.readings = readings;
    this.version = version;
  }

  public void reverseSeed() throws AppException {

    DynamicProgram dp = DynamicProgram.create(lcg);
    
    List<Integer> orderedReadings = generateReadings();

    for (int index = 0; index < HOPPERS; index++) {
      dp.add(JavaCalls.nextInt(INVENTORIES_ABOVE_HOPPER).equalTo(orderedReadings.get(index)));
    }

    reversedSeed = dp.reverse().findFirst().orElseThrow(() -> new AppException(
    		OperationKey.REVERSAL,
    		ErrorKey.NO_SEED_FOUND
    	));
  }
  
  public List<Integer> generateReadings() throws AppException {
	  	
	  if(!settings.useCoordinates()) return readings;
	  	
	  List<BlockPos> coordinates = new ArrayList<>();
	  for (BlockPos pos : settings.hopperCoordinates()) {
	  	  int x = (pos.x < 0) ? pos.x - 1 : pos.x;
	  	  int z = (pos.z < 0) ? pos.z - 1 : pos.z;
				
		  int localX = x & (Minecraft.CHUNK_SIDE_LENGTH - 1);
		  int localZ = z & (Minecraft.CHUNK_SIDE_LENGTH - 1);
		  
		  BlockPos position = version == MinecraftVersion.v1_8_to_1_8_9 ? new BlockPos(pos.x, pos.y, pos.z) : new BlockPos(localX, pos.y, localZ);
		  position.setVersion(version);
		  
		  coordinates.add(position);
	  }
	  	
	  int tripleCount = (settings.tileEntities() + 2) / 3;
	
	  int nextPowerOf2 = tripleCount <= 1 ? 1 : Integer.highestOneBit(tripleCount - 1) << 1;
	
	  int capacity = Math.max(16, nextPowerOf2 << 2);
	  	
      Map<BlockPos, Integer> map = new HashMap<>(capacity);
	  	
      for (int i = 0; i < Reversal.HOPPERS; i++) {
          map.put(coordinates.get(i), readings.get(i));
      }
	      
	  System.out.println(map.values());
	  System.out.println(capacity);
	
	  return new ArrayList<>(map.values());
  }
}