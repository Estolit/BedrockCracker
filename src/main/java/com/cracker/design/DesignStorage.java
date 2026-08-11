package com.cracker.design;

import com.cracker.minecraft.MinecraftVersion;
import com.cracker.util.AppFiles;
import com.cracker.util.JsonFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DesignStorage {
	
	private final File designsDirectory = AppFiles.getDesignsDirectory();

    private final Map<String, Design> designs = new HashMap<>();

    private DesignStorageListener listener;
    
    public interface DesignStorageListener {
    	void designChanged();
    }

    public void setListener(DesignStorageListener listener) {
        this.listener = listener;
    }

    private void notifyChange() {
        if (listener != null) listener.designChanged();
    }

    public void init() throws IOException {

        File[] files = designsDirectory.listFiles((dir, name) -> name.endsWith(".json"));

        if (files == null) throw new IOException("Could not find the designs directory.");

        for (File file : files) {
            Design design = JsonFile.read(file, Design.class);
            designs.put(design.name(), design);
        }
    }

    public Map<String, Design> getDesigns() {
        return designs;
    }

    public Optional<Design> getDesign(String name) {
        return Optional.ofNullable(designs.get(name));
    }

    public List<Design> getCompatible(MinecraftVersion version) {

        List<Design> compatible = new ArrayList<>();

        for (Design design : designs.values()) {
            if (design.compatibleVersions().contains(version)) compatible.add(design);
        }

        return compatible;
    }

    public void save(Design design) throws IOException {

        File file = AppFiles.getDesignFile(design.name());

        JsonFile.write(file, design);

        designs.put(design.name(), design);

        notifyChange();
    }

    public void delete(String designName) throws IOException {

        File file = AppFiles.getDesignFile(designName);

        if (file.exists() && !file.delete()) throw new IOException("Could not delete design: " + designName);

        designs.remove(designName);

        notifyChange();
    }
}
