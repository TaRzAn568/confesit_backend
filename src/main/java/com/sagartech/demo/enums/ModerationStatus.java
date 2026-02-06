package com.sagartech.demo.enums;

public enum ModerationStatus {
    PENDING,    // Awaiting moderation
    APPROVED,   // Visible to public
    REJECTED,   // Rejected by moderator
    FLAGGED     // Auto-flagged for review (spam detection)
}
