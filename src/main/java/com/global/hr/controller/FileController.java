package com.global.hr.controller;

import com.global.hr.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileController {
    @Autowired
    private ParallelProcessorService processorService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Integer>> handleFileUpload(@RequestParam("file") MultipartFile file) throws Exception {
        Path tempFile = Files.createTempFile("upload-", ".tmp");
        file.transferTo(tempFile.toFile());
        Map<String, Integer> result = processorService.processFile(tempFile);
        return ResponseEntity.ok(result);
    }
}