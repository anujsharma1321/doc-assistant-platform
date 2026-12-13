package com.example.docassistant.document.extraction;

import java.nio.file.Path;

public interface DocumentTextExtractor {

    String extract(Path filePath);
}
