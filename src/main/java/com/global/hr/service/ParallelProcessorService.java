package com.global.hr.service;

import com.global.hr.tasks.*;
import com.global.hr.utils.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ParallelProcessorService {
    @Autowired
    private ExecutorService executorService;

    public Map<String, Integer> processFile(Path path) throws IOException, InterruptedException, ExecutionException {
        List<List<String>> chunks = FileChunker.splitIntoChunks(path, 500);
        List<Future<Map<String, AtomicInteger>>> futures = new ArrayList<>();

        for (List<String> chunk : chunks) {
            futures.add(executorService.submit(new FileProcessingTask(chunk)));
        }

        Map<String, Integer> finalResult = new ConcurrentHashMap<>();
        for (Future<Map<String, AtomicInteger>> future : futures) {
            Map<String, AtomicInteger> partial = future.get();
            partial.forEach((k, v) -> finalResult.merge(k, v.get(), Integer::sum));
        }
        return finalResult;
    }
}