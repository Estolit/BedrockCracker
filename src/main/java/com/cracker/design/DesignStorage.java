package com.cracker.design;

import com.cracker.exception.AppException;
import com.cracker.gui.dialog.InfoDialog;
import com.cracker.minecraft.MinecraftVersion;
import com.cracker.translation.ErrorKey;
import com.cracker.translation.OperationKey;
import com.cracker.translation.Translations;
import com.cracker.util.AppFiles;
import com.cracker.util.JsonFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DesignStorage {
	
	public static final DesignStorage INSTANCE = new DesignStorage();
	
	private File designsDirectory;

    private final Map<String, Design> designs = new HashMap<>();

    private Runnable designListener;

    public void setDesignListener(Runnable listener) {
        designListener = listener;
    }

    public void init() throws AppException {
    	designsDirectory = AppFiles.getDesignsDirectory();
    		
    	if (!designsDirectory.exists()) throw new AppException(
				OperationKey.LOAD_DESIGN,
				ErrorKey.DIRECTORY_NOT_FOUND
			);

        File[] files = designsDirectory.listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null) throw new AppException(
        		OperationKey.LOAD_DESIGN,
        		ErrorKey.FILE_NOT_FOUND
        	);

        designs.clear(); 
        for (File file : files) {
        	try {
            Design design = JsonFile.read(file, Design.class);
            designs.put(design.name(), design);
            
        	} catch (IOException e) {
            	throw new AppException(
            			OperationKey.LOAD_DESIGN,
            			ErrorKey.IO_ERROR,
            			e
            		);
            }
        }
        if (designListener != null) designListener.run();
    }

    public Map<String, Design> getDesigns() {
        return designs;
    }

    public Design getDesign(String name) throws AppException {
        Design design = designs.get(name);
        
        if (design == null) throw new AppException(
        		OperationKey.LOAD_DESIGN,
        		ErrorKey.NOT_FOUND,
        		name
        	);
        
        return design;
    }

    public List<Design> getCompatible(MinecraftVersion version) {

        List<Design> compatible = new ArrayList<>();

        for (Design design : designs.values()) {
            if (design.compatibleVersions().contains(version)) compatible.add(design);
        }

        return compatible; //Probably log there isn't a design for a given version too TODO
    }

    public void save(Design design) throws AppException {

        File file = AppFiles.getDesignFile(design.name()); //Probably warn the user a design file with that name already exists and it will be replaced. TODO

        if (file.exists()) {
        	boolean confirmation = InfoDialog.display(
	        		Translations.INSTANCE.get(OperationKey.SAVE_DESIGN),
	        		Translations.INSTANCE.get(OperationKey.SAVE_DESIGN.confirmationKey()),
	        		Translations.INSTANCE.get(OperationKey.SAVE_DESIGN.confirmationMessageKey(), design.name()),
	        		InfoDialog.Type.CONFIRMATION
        	);
        	if(!confirmation) return;
        }
        
        try {
        	JsonFile.write(file, design);
        	
        } catch (IOException e) {
        	throw new AppException(
        			OperationKey.SAVE_DESIGN,
        			ErrorKey.IO_ERROR,
        			e,
        			design.name()
        		);
        }
        

        designs.put(design.name(), design);

        designListener.run();
        
	    InfoDialog.display(
	    		Translations.INSTANCE.get(OperationKey.SAVE_DESIGN),
	            Translations.INSTANCE.get(OperationKey.SAVE_DESIGN.successKey()),
	            Translations.INSTANCE.get(OperationKey.SAVE_DESIGN.successMessageKey(), design.name()),
	            InfoDialog.Type.SUCCESS
	    );
    }

    public void delete(String name) throws AppException {

        File file = AppFiles.getDesignFile(name);

        if (file.exists() && !file.delete()) throw new AppException(
        		OperationKey.DELETE_DESIGN,
        		ErrorKey.IO_ERROR,
        		name
        	);

        designs.remove(name);

        designListener.run();
    }
}
