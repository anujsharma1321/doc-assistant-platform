package com.example.docassistant.auth.dto;

import java.util.UUID;

public record CurrentUserResponse(
        UUID userId,
        UUID companyId,
        String fullName,
        String email,
        String role
) {}