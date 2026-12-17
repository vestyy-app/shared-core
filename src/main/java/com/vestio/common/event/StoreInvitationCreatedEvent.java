package com.vestio.common.event;

import java.util.UUID;
import java.util.Objects;

/** Committed invitation snapshot shared by backend delivery and email consumers. */
public record StoreInvitationCreatedEvent(UUID deliveryId, UUID invitationId, UUID storeId, String storeName,
        UUID inviterId, String inviterName, String recipientEmail, UUID recipientId, String role) {
    public StoreInvitationCreatedEvent {
        Objects.requireNonNull(deliveryId);
        Objects.requireNonNull(invitationId);
        Objects.requireNonNull(storeId);
        Objects.requireNonNull(storeName);
        Objects.requireNonNull(inviterId);
        Objects.requireNonNull(inviterName);
        Objects.requireNonNull(recipientEmail);
        if ("EDITOR".equals(role)) role = "MANAGER"; // Compatibility with pre-migration messages.
        if (!"MANAGER".equals(role)) throw new IllegalArgumentException("Invalid invitation role");
    }
}
