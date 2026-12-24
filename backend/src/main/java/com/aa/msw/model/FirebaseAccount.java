package com.aa.msw.model;

import java.time.OffsetDateTime;
import java.util.List;

public record FirebaseAccount(
        String email,
        boolean isEmailVerified,
        String name,
        String photoUrl,
        List<String> loginMethods,
        OffsetDateTime createdAt,
        OffsetDateTime lastLoginAt
) {
}
