package com.cracker.settings;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

import com.cracker.AppFiles;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

public class Settings {

  private static final ObjectMapper MAPPER = new ObjectMapper().enable(
      SerializationFeature.INDENT_OUTPUT);

  private final HashMap<String, UserSettings> profiles;

  public HashMap<String, UserSettings> getProfiles() {
    return profiles;
  }

  private final File settingsFile;

  public Settings() {

    this.settingsFile = AppFiles.getProfilesFile();
    this.profiles = loadProfiles();
  }

  public UserSettings getProfile(String name) {

    return profiles.get(name);
  }

  public void saveProfile(String name, UserSettings settings) {

    profiles.put(name, settings);
    writeProfiles();
  }

  public void deleteProfile(String name) {

    profiles.remove(name);
    writeProfiles();
  }

  private HashMap<String, UserSettings> loadProfiles() {

    try {
      if (!settingsFile.exists()) {
        return new HashMap<String, UserSettings>();
      }

      return MAPPER.readValue(
          settingsFile,
          new TypeReference<HashMap<String, UserSettings>>() {
          }
      );

    } catch (IOException e) {
      e.printStackTrace();
      return new HashMap<String, UserSettings>();
    }
  }

  private void writeProfiles() {

    try {
      MAPPER.writeValue(settingsFile, profiles);
    } catch (IOException e) {
      e.printStackTrace();
    }
  }

}
