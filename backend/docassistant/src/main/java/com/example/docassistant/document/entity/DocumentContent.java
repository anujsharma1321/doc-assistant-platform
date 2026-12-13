package com.example.docassistant.document.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "document_contents")
@Getter
@NoArgsConstructor
public class DocumentContent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false, unique = true)
    private Document document;

    @Column(name = "extracted_text", nullable = false, columnDefinition = "TEXT")
    private String extractedText;

    @Column(name = "character_count", nullable = false)
    private long characterCount;

    @Column(name = "extracted_at", nullable = false)
    private Instant extractedAt;

    public DocumentContent(Document document, String extractedText) {
        this.document = document;
        this.extractedText = extractedText;
        this.characterCount = extractedText.length();
        this.extractedAt = Instant.now();
    }
}