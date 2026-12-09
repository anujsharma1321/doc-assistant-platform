package com.example.docassistant.document.service;

import com.example.docassistant.company.entity.Company;
import com.example.docassistant.company.repository.CompanyRepository;
import com.example.docassistant.document.dto.DocumentUploadResponse;
import com.example.docassistant.document.entity.Document;
import com.example.docassistant.document.repository.DocumentRepository;
import com.example.docassistant.document.storage.FileStorageService;
import com.example.docassistant.user.entity.User;
import com.example.docassistant.user.repository.UserRepository;
import com.example.docassistant.user.security.UserPrincipal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "txt");

    private final DocumentRepository documentRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public DocumentService(
            DocumentRepository documentRepository,
            CompanyRepository companyRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {

        this.documentRepository = documentRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public DocumentUploadResponse upload(
            MultipartFile file,
            UserPrincipal principal) {

        validateFile(file);

        UUID companyId = principal.getCompanyId();
        UUID userId = principal.getId();

        Company company = companyRepository.findById(companyId)
                .orElseThrow(() ->
                        new IllegalStateException("Company not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        String originalFilename = file.getOriginalFilename();

        String extension = getExtension(originalFilename);

        String storageKey = UUID.randomUUID() + "." + extension;

        boolean stored = false;

        try {

            fileStorageService.store(
                    file.getInputStream(),
                    storageKey
            );

            stored = true;

            Document document = new Document(
                    company,
                    user,
                    originalFilename,
                    storageKey,
                    getSafeContentType(extension),
                    file.getSize()
            );

            Document savedDocument =
                    documentRepository.saveAndFlush(document);

            return new DocumentUploadResponse(
                    savedDocument.getId(),
                    savedDocument.getOriginalFilename(),
                    savedDocument.getContentType(),
                    savedDocument.getFileSizeBytes(),
                    savedDocument.getStatus(),
                    savedDocument.getCreatedAt()
            );

        } catch (IOException | RuntimeException ex) {

            if (stored) {
                try {
                    fileStorageService.delete(storageKey);
                } catch (IOException cleanupException) {
                    ex.addSuppressed(cleanupException);
                }
            }

            throw new RuntimeException(
                    "Document upload failed",
                    ex
            );
        }
    }

    private void validateFile(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size cannot exceed 10 MB"
            );
        }

        String extension = getExtension(file.getOriginalFilename());

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Only PDF and TXT files are allowed"
            );
        }
    }

    private String getExtension(String filename) {

        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Invalid filename");
        }

        int index = filename.lastIndexOf('.');

        if (index < 0 || index == filename.length() - 1) {
            throw new IllegalArgumentException("Invalid file extension");
        }

        return filename.substring(index + 1)
                .toLowerCase(Locale.ROOT);
    }

    private String getSafeContentType(String extension) {

        return switch (extension) {
            case "pdf" -> "application/pdf";
            case "txt" -> "text/plain";
            default -> throw new IllegalArgumentException(
                    "Unsupported file type"
            );
        };
    }
}