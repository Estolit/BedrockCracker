package com.cracker.design;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.GZIPInputStream;

public final class Schematic {

    public record Block(int id, int data, int x, int y, int z) {

        public String toString() {
                return String.format("Block[id=%d, data=%d, x=%d, y=%d, z=%d]", id, data, x, y, z);
            }
        }

    public record SchematicData(int width, int height, int length, byte[] blocks, byte[] data) {

        public int getBlockId(int x, int y, int z) {
                return blocks[y * width * length + z * width + x] & 0xFF;
            }
    
            public int getBlockData(int x, int y, int z) {
                int index = y * width * length + z * width + x;
                return data != null && index < data.length ? data[index] & 0xFF : 0;
            }
    
            public List<Block> getBlocks() {
                return getBlocks(true, true);
            }
    
            public List<Block> getBlocks(boolean includeAir, boolean includeData) {
                List<Block> result = new ArrayList<>();
                for (int y = 0; y < height; y++) {
                    for (int z = 0; z < length; z++) {
                        for (int x = 0; x < width; x++) {
                            int index = y * width * length + z * width + x;
                            int id = blocks[index] & 0xFF;
    
                            if (includeAir || id != 0) {
                                int blockData = includeData && data != null && index < data.length ?
                                        data[index] & 0xFF : 0;
                                result.add(new Block(id, blockData, x, y, z));
                            }
                        }
                    }
                }
                return result;
            }
        }

    public static SchematicData load(File file) throws IOException {
        try (DataInputStream in = new DataInputStream(
                new GZIPInputStream(new FileInputStream(file)))) {

            // Validate NBT format
            if (in.readByte() != 10) throw new IOException("Invalid NBT format");

            // Skip root name
            in.skipBytes(in.readShort());

            // Parse tags
            int width = 0, height = 0, length = 0;
            byte[] blocks = null;
            byte[] blockData = null;

            while (true) {
                byte type = in.readByte();
                if (type == 0) break;

                String name = readString(in);

                switch (type) {
                    case 2: // Short
                        short s = in.readShort();
                        switch (name) {
                            case "Width": width = s; break;
                            case "Height": height = s; break;
                            case "Length": length = s; break;
                        }
                        break;
                    case 3: // Int
                        int i = in.readInt();
                        switch (name) {
                            case "Width": width = i; break;
                            case "Height": height = i; break;
                            case "Length": length = i; break;
                        }
                        break;
                    case 7: // Byte array
                        int len = in.readInt();
                        byte[] arr = new byte[len];
                        in.readFully(arr);
                        if (name.equals("Blocks")) blocks = arr;
                        else if (name.equals("Data")) blockData = arr;
                        break;
                    case 11: // Int array
                        int intLen = in.readInt();
                        byte[] byteArr = new byte[intLen];
                        for (int j = 0; j < intLen; j++) byteArr[j] = (byte) in.readInt();
                        if (name.equals("Blocks")) blocks = byteArr;
                        break;
                    default:
                        skipTag(in, type);
                }
            }

            if (width != 240 || height == 0 || length != 240) {
                throw new IOException("Invalid schematic dimensions");
            }
            if (blocks == null) {
                throw new IOException("No block data found");
            }

            return new SchematicData(width, height, length, blocks, blockData);
        }
    }

    private static String readString(DataInputStream in) throws IOException {
        byte[] bytes = new byte[in.readShort()];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static void skipTag(DataInputStream in, byte type) throws IOException {
        switch (type) {
            case 1: in.readByte(); break;
            case 2: in.readShort(); break;
            case 3: in.readInt(); break;
            case 4: in.readLong(); break;
            case 5: in.readFloat(); break;
            case 6: in.readDouble(); break;
            case 7: in.skipBytes(in.readInt()); break;
            case 8: in.skipBytes(in.readShort()); break;
            case 9:
                byte listType = in.readByte();
                int listLen = in.readInt();
                for (int i = 0; i < listLen; i++) skipTag(in, listType);
                break;
            case 10:
                while (true) {
                    byte inner = in.readByte();
                    if (inner == 0) break;
                    in.skipBytes(in.readShort());
                    skipTag(in, inner);
                }
                break;
            case 11: in.skipBytes(in.readInt() * 4); break;
        }
    }
}