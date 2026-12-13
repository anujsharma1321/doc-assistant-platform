package com.example.docassistant.document.repository;


import com.example.docassistant.document.entity.DocumentContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentContentRepository
        extends JpaRepository<DocumentContent, UUID> {

    boolean existsByDocument_Id(UUID documentId);
}
