package com.example.docassistant.document.extraction;

import java.io.IOException;
import java.nio.file.Path;

public interface DocumentTextExtractor {

    boolean supports(String filename);

    String extract(Path filePath) throws IOException;
}
