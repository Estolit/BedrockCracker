package com.cracker;

import java.io.File;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;

public final class AppFiles {
	
	/*
	 * Get program directory.
	 * 
	 * The method below will find the directory from which the program is running.
	 * If the directory is a file, then the program is running from a JAR file.
	 * If the directory is not a file, then the program is running directly from an IDE.
	 */
	
    public static File getAppDirectory() {
    	
        try {
        	
            File location = new File(AppFiles.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            
            if (location.isFile()) {
            	
                return location.getParentFile();
                
            } else {
            	
                return new File(System.getProperty("user.dir"));
            }
            
        } catch (URISyntaxException e) {
        	
            throw new RuntimeException("", e); //TODO
        }
    }
    
    /*
     * Get file inside program directory.
     * 
     * This method returns any given file inside the program directory, as it calls the getAppDirectory method.
     */
    
    public static File getAppFile(String relativePath) {
    	
        return new File(getAppDirectory(), relativePath);
    }
    
    /*
     * Get Profiles JSON file.
     * 
     * The method below returns the Profiles file so that the Settings class can easily manage settings profiles.
     */
    
    public static File getProfilesFile() {
    	
        return getAppFile("Profiles.json");
    }
    
    /*
     * Get designs directory.
     * 
     * This method will return the path to the designs directory, where design files will be stored.
     */
    
    public static File getDesignsDirectory() {
    	
        return getAppFile("designs");
    }
    
    /*
     * Get design file.
     * 
     * This method will simply return a specific design from the designs directory.
     */
    
    public static File getDesignFile(String designName) {
    	
        return new File(getDesignsDirectory(), designName + ".json");
    }
    
    /*
     * Get list of design names.
     * 
     * The method below will list every JSON file in the designs folder, get the name of each file, and add it to a list.
     * It gets used by the Settings panel, as the design drop-down selection needs to display every available design.
     */
    
    public static List<String> getDesignNames() {
    	
        List<String> names = new ArrayList<>();

        File[] files = getDesignsDirectory().listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null) return names;
        	
        for (File file : files) {
            	
            String name = file.getName();
            names.add(name.substring(0, name.length() - 5));
        }

        return names;
    }
}