package com.cracker.profiles;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import com.cracker.AppFiles;
import com.cracker.settings.Settings;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

public class ProfileStorage {

  private static final ObjectMapper MAPPER = new ObjectMapper().enable(
      SerializationFeature.INDENT_OUTPUT);

  private final HashMap<String, Settings> profiles;

  public HashMap<String, Settings> getProfiles() {
    return profiles;
  }

  private final File profilesFile;

  public ProfileStorage() {

    this.profilesFile = AppFiles.getProfilesFile();
    this.profiles = loadProfiles();
  }

  public Settings getProfile(String name) {

    return profiles.get(name);
  }

  public void saveProfile(String name, Settings settings) {

    profiles.put(name, settings);
    writeProfiles();
  }

  public void deleteProfile(String name) {

    profiles.remove(name);
    writeProfiles();
  }

  private HashMap<String, Settings> loadProfiles() {

    try {
      if (!profilesFile.exists()) {
        return new HashMap<String, Settings>();
      }

      return MAPPER.readValue(
          profilesFile,
          new TypeReference<HashMap<String, Settings>>() {
          }
      );

    } catch (IOException e) {
      e.printStackTrace();
      return new HashMap<String, Settings>();
    }
  }

  private void writeProfiles() {

    try {
      MAPPER.writeValue(profilesFile, profiles);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

}
