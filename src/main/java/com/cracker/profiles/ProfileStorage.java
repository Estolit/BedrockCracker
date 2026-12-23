package com.cracker.profiles;

import com.cracker.exception.AppException;
import com.cracker.gui.dialog.InfoDialog;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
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
	
	  public static final ProfileStorage INSTANCE = new ProfileStorage();

    private File profilesFile;
    
    private final Map<String, Profile> profiles = new HashMap<>();
    
    public void init() throws AppException {
    	profilesFile = AppFiles.getProfilesFile();
        
        if (!profilesFile.exists()) throw new AppException(
        		OperationKey.LOAD_PROFILE,
        		ErrorKey.FILE_NOT_FOUND
        	);
        
        List<Profile> profiles = new ArrayList<Profile>();
        try {
        	profiles = JsonFile.read(profilesFile, new TypeReference<List<Profile>>() {});
        	
        } catch (IOException e) {
        	throw new AppException(
        			OperationKey.LOAD_PROFILE,
        			ErrorKey.IO_ERROR,
        			e
        		);
        }
		
		
		for (Profile profile : profiles) {
			this.profiles.put(profile.name(), profile);
		}
    }

    public Map<String, Profile> getProfiles() {
        return profiles;
    }

    public Profile getProfile(String name) throws AppException {
    	Profile profile = profiles.get(name);
    	
        if (profile == null) throw new AppException(
        		OperationKey.LOAD_PROFILE,
        		ErrorKey.NOT_FOUND,
        		name
        	);
        return profile;
    }

    public void save(Profile profile) throws AppException {

        if (profiles.get(profile.name()) != null) {
        	boolean confirmation = InfoDialog.display(
	        		Translations.INSTANCE.get(OperationKey.SAVE_PROFILE),
	        		Translations.INSTANCE.get(OperationKey.SAVE_PROFILE.confirmationKey()),
	        		Translations.INSTANCE.get(OperationKey.SAVE_PROFILE.confirmationMessageKey(), profile.name()),
	        		InfoDialog.Type.CONFIRMATION
        	);
        	if(!confirmation) return;
        }
    		
        try {
            profiles.put(profile.name(), profile);
        	write();
        	
        } catch (IOException e) {
        	throw new AppException(
        			OperationKey.SAVE_PROFILE,
        			ErrorKey.IO_ERROR,
        			e
        		);
        }
        
    	InfoDialog.display(
    			Translations.INSTANCE.get(OperationKey.SAVE_PROFILE),
    			Translations.INSTANCE.get(OperationKey.SAVE_PROFILE.successKey()),
    			Translations.INSTANCE.get(OperationKey.SAVE_PROFILE.successMessageKey(), profile.name()),
    			InfoDialog.Type.SUCCESS
    	);
    }

    public void delete(String name) throws AppException {
        try {
            profiles.remove(name);
        	write();
        	
        } catch (IOException e) {
        	throw new AppException(
        			OperationKey.DELETE_PROFILE,
        			ErrorKey.IO_ERROR,
        			e,
        			name
        		);
        }
    }

    private void write() throws IOException {
    	List<Profile> profiles = new ArrayList<Profile>();
    	
    	for (Profile profile : this.profiles.values()) {
    		profiles.add(profile);
    	}
    	
        JsonFile.write(profilesFile, profiles);
    }
}
