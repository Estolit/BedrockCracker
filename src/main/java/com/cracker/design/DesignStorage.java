package com.cracker.design;

import com.cracker.AppFiles;
import com.cracker.minecraft.MinecraftVersion;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class DesignStorage {
	
    private final List<Design> designs = new ArrayList<>();
    
    private final DesignBuilder designBuilder = new DesignBuilder();
    
    private DesignStorageListener listener;
    
    public void save(String designName, List<MinecraftVersion> compatibleVersions, int defaultDelay, int instantLineCalls, File schematicFile) throws IOException {
    	
    	designBuilder.generateJson(designName, compatibleVersions, defaultDelay, instantLineCalls, schematicFile);
    	
    	designs.clear();
    	
    	loadAll();
    	
    	notifyChange();
    }
    
    public void delete(String designName) throws IOException {
    	
    	Design design = findByName(designName).orElse(null);
    	
    	design.file().delete();
    	
    	designs.clear();
    	
    	loadAll();	
    	
    	notifyChange();
    }
    
    public void loadAll() throws IOException {

        File[] files = AppFiles.getDesignsDirectory().listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null) throw new IOException("Could not access designs directory.");

        DesignLoader loader = new DesignLoader();

        for (File file : files) {
        	
            designs.add(loader.load(file));
        }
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
	
	public void setListener(DesignStorageListener listener) {
		
	    this.listener = listener;
	}

	private void notifyChange() {
		
	    if (listener != null) listener.designChanged();
	}
}
