package com.global.hr.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileChunker {
    public static List<List<String>> splitIntoChunks(Path path, int chunkSize) throws IOException {
        List<String> lines = Files.readAllLines(path);
        List<List<String>> chunks = new ArrayList<>();

        for (int i = 0; i < lines.size(); i += chunkSize) {
            chunks.add(lines.subList(i, Math.min(i + chunkSize, lines.size())));
        }
        return chunks;
    }
}