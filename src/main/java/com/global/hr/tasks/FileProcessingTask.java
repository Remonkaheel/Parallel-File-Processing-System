package com.global.hr.tasks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class FileProcessingTask implements Callable<Map<String, AtomicInteger>> {
    private final List<String> chunk;

    public FileProcessingTask(List<String> chunk) {
        this.chunk = chunk;
    }

    @Override
    public Map<String, AtomicInteger> call() {
        Map<String, AtomicInteger> result = new ConcurrentHashMap<>();
        for (String line : chunk) {
            List<String> words = extractWordsFromLine(line);
            for (String word : words) {
                result.computeIfAbsent(word, k -> new AtomicInteger()).incrementAndGet();
            }
        }
        return result;
    }

    private List<String> extractWordsFromLine(String line) {
        List<String> words = new ArrayList<>();
        String[] columns = line.split(",");
        for (String col : columns) {
            String[] tokens = col.trim().split("\\s+");
            for (String word : tokens) {
                word = word.replaceAll("[^a-zA-Z0-9]", ""); 
                if (!word.isEmpty()) {
                    words.add(word);
                }
            }
        }
        return words;
    }
}
