package com.example.docassistant.document.extraction;


import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class TxtTextExtractor implements DocumentTextExtractor {

    @Override
    public boolean supports(String filename) {
        return filename.toLowerCase().endsWith(".txt");
    }

    public String extract(Path filePath) throws IOException {
        return Files.readString(filePath, StandardCharsets.UTF_8);
    }
}