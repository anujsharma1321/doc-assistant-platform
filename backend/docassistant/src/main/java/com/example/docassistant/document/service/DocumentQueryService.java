package com.example.docassistant.document.service;
import com.example.docassistant.common.exception.ResourceNotFoundException;
import com.example.docassistant.document.dto.DocumentResponse;
import com.example.docassistant.document.entity.Document;
import com.example.docassistant.document.repository.DocumentRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentQueryService {

    private final DocumentRepository documentRepository;

    @Transactional(readOnly = true)
    public DocumentResponse getDocument(
            UUID documentId,
            UUID companyId
    ) {
        Document document = documentRepository
                .findByIdAndCompany_Id(documentId, companyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Document not found"));

        return toResponse(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getDocuments(UUID companyId) {

        return documentRepository
                .findAllByCompany_IdOrderByCreatedAtDesc(companyId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private DocumentResponse toResponse(Document document) {

        return new DocumentResponse(
                document.getId(),
                document.getOriginalFilename(),
                document.getContentType(),
                document.getFileSizeBytes(),
                document.getStatus(),
                document.getFailureReason(),
                document.getCreatedAt()
        );
    }
}