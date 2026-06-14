package com.cracker.manipulation;

import com.seedfinding.latticg.util.Rand;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.function.Supplier;

public class LogRandom {
	
    private static final String FILE_NAME = "simulation_log.csv";
    
    private final Rand rand;
    private final PrintWriter csv;
    private final boolean loggingEnabled;
    
    public LogRandom(long seed, boolean logging) throws IOException {
    	
        this.rand = Rand.ofInternalSeed(Reversal.lcg, seed);
        this.loggingEnabled = logging;
    	this.csv = (logging) ? new PrintWriter(new FileWriter(FILE_NAME)) : null;
	    if (logging) { this.csv.println("method,argument,result"); }  
    }

    private <T> T log(String method, Object arg, Supplier<T> action) {
    	
        T result = action.get();
        
        if (loggingEnabled) {
        	csv.printf("%s,%s,%s%n",
        	        method,
        	        arg == null ? "" : arg.toString(),
        	        result);
	        csv.flush();
        }
        return result;
    }
    
    public void advance(long skips) {
    	rand.advance(skips);
    }
    
    public int nextInt(int bound) {
        return log("nextInt", bound, () -> rand.nextInt(bound));
    }
    
    public float nextFloat() {
        return log("nextFloat", "", rand::nextFloat);
    }
    
    public double nextDouble() {
        return log("nextDouble", "", rand::nextDouble);
    }
    
    public long getSeed() {
        return rand.getSeed();
    }
    
    public void setInternalSeed(long seed) {
        log("setInternalSeed", seed, () -> {
            rand.setInternalSeed(seed);
            return seed;
        });
    }
    
    public LogRandom copy() throws IOException {
        return new LogRandom(rand.getSeed(), false);
    }
    
    public void close() {
        if (csv != null) {
            csv.close();
        }
    }
}