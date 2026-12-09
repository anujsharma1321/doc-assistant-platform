package com.example.docassistant.document.repository;


import com.example.docassistant.document.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository
        extends JpaRepository<Document, UUID> {

    Optional<Document> findByIdAndCompany_Id(
            UUID documentId,
            UUID companyId
    );

    List<Document> findAllByCompany_IdOrderByCreatedAtDesc(
            UUID companyId
    );

    boolean existsByIdAndCompany_Id(
            UUID documentId,
            UUID companyId
    );
}