package com.cracker.design;

import com.cracker.AppFiles;
import com.cracker.minecraft.MinecraftVersion;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DesignStorage {
	
    private final List<Design> designs = new ArrayList<>();
    
    public void loadAll() throws IOException {

        File[] files = AppFiles.getDesignsDirectory().listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null) throw new IOException("Could not access designs directory.");

        DesignLoader loader = new DesignLoader();

        for (File file : files) {
        	
            designs.add(loader.load(file));
        }
    }
    
    public List<Design> getAll() {
    	
        return designs;
    }
    
    public List<Design> getCompatible(MinecraftVersion version) {

        List<Design> compatible = new ArrayList<>();

        for (Design design : designs) {
        	
            if (design.compatibleVersions().contains(version)) compatible.add(design);
        }

        return compatible;
    }
    
    public Optional<Design> findByName(String name) {

        return designs.stream().filter(d -> d.name().equals(name)).findFirst();
    }
}
