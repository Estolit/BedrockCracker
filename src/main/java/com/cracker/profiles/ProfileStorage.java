package com.cracker.profiles;

import com.cracker.util.AppFiles;
import com.cracker.util.JsonFile;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProfileStorage {

    private final File profilesFile = AppFiles.getProfilesFile();
    
    private final Map<String, Profile> profiles = new HashMap<>();
    
    public void init() throws IOException {
        
        List<Profile> profiles = new ArrayList<Profile>();
        
        if (!profilesFile.exists()) throw new IOException("Could not find the Profiles file.");
        
		profiles = JsonFile.read(profilesFile, new TypeReference<List<Profile>>() {});
		
		for (Profile profile : profiles) {
			this.profiles.put(profile.name(), profile);
		}
    }

    public Map<String, Profile> getProfiles() {
        return profiles;
    }

    public Profile getProfile(String name) {
        return profiles.get(name);
    }

    public void save(Profile profile) throws IOException {
        profiles.put(profile.name(), profile);
        write();
    }

    public void delete(String name) throws IOException {
        profiles.remove(name);
        write();
    }

    private void write() throws IOException {
    	List<Profile> profiles = new ArrayList<Profile>();
    	for (Profile profile : this.profiles.values()) {
    		profiles.add(profile);
    	}
        JsonFile.write(profilesFile, profiles);
    }
}
