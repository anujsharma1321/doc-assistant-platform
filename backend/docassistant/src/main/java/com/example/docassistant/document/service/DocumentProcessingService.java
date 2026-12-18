package com.example.docassistant.document.service;

import com.example.docassistant.document.entity.Document;
import com.example.docassistant.document.entity.DocumentContent;
import com.example.docassistant.document.enums.DocumentStatus;
import com.example.docassistant.document.extraction.DocumentTextExtractor;
import com.example.docassistant.document.extraction.PdfTextExtractor;
import com.example.docassistant.document.extraction.TxtTextExtractor;
import com.example.docassistant.document.repository.DocumentContentRepository;
import com.example.docassistant.document.repository.DocumentRepository;
import com.example.docassistant.document.storage.FileStorageService;
import com.example.docassistant.common.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentProcessingService {

    private static final int MAX_EXTRACTED_CHARACTERS = 1_000_000;

    private final DocumentRepository documentRepository;
    private final DocumentContentRepository contentRepository;
    private final FileStorageService fileStorageService;
    private final List<DocumentTextExtractor> extractors;

    @Transactional
    public void processDocument(UUID documentId, UUID companyId) {

        Document document = documentRepository
                .findByIdAndCompany_Id(documentId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));

        if (document.getStatus() != DocumentStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending documents can be processed");
        }

        try {
            document.updateStatus(DocumentStatus.PROCESSING);
            documentRepository.saveAndFlush(document);

            Path filePath = fileStorageService.load(
                    document.getStorageKey()
            );

            String filename = document.getOriginalFilename();

            DocumentTextExtractor extractor = extractors.stream()
                    .filter(item -> item.supports(filename))
                    .findFirst()
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Unsupported document format"
                            ));

            String extractedText = extractor.extract(filePath).trim();
           /* String extractedText;

            if (filename.endsWith(".pdf")) {
                extractedText = pdfTextExtractor.extract(filePath);
            } else if (filename.endsWith(".txt")) {
                extractedText = txtTextExtractor.extract(filePath);
            } else {
                throw new IllegalArgumentException(
                        "Unsupported document format");
            }

            extractedText = extractedText.trim();
                */
            if (extractedText.isBlank()) {
                throw new IllegalArgumentException(
                        "No readable text found in document");
            }

            if (extractedText.length() > MAX_EXTRACTED_CHARACTERS) {
                throw new IllegalArgumentException(
                        "Extracted text exceeds the allowed limit");
            }

            DocumentContent content =
                    new DocumentContent(document, extractedText);

            contentRepository.save(content);

            document.updateStatus(DocumentStatus.COMPLETED);
            documentRepository.save(document);

        } catch (IOException | RuntimeException exception) {

            document.markFailed("Document text extraction failed");
            documentRepository.save(document);

            // Log the detailed exception server-side in a later
            // logging-hardening milestone.
        }
    }
}