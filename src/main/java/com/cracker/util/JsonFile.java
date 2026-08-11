package com.cracker.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;

public final class JsonFile {

    private static final ObjectMapper MAPPER = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    private JsonFile() {}

    public static <T> T read(File file, Class<T> type) throws IOException {
        return MAPPER.readValue(file, type);
    }

    public static <T> T read(File file, TypeReference<T> type) throws IOException {
        return MAPPER.readValue(file, type);
    }

    public static void write(File file, Object value) throws IOException {
        File parent = file.getParentFile();

        if (parent != null) parent.mkdirs();

        MAPPER.writeValue(file, value);
    }
}
