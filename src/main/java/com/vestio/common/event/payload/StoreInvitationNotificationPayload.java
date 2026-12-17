package com.vestio.common.event.payload;

import java.util.Objects;
import java.util.UUID;

/** Shared notification payload for invitation delivery and its recipient's response. */
public record StoreInvitationNotificationPayload(UUID invitationId, UUID storeId, String storeName, String storeSlug,
        String inviterName, String recipientName, String role, String status) implements NotificationPayload {
    public StoreInvitationNotificationPayload {
        Objects.requireNonNull(invitationId);
        Objects.requireNonNull(storeId);
        Objects.requireNonNull(storeName);
        Objects.requireNonNull(storeSlug);
        Objects.requireNonNull(inviterName);
        Objects.requireNonNull(recipientName);
        if ("EDITOR".equals(role)) role = "MANAGER"; // Compatibility with pre-migration messages.
        if (!"MANAGER".equals(role)) throw new IllegalArgumentException("Invalid invitation role");
        if (!"PENDING".equals(status) && !"ACCEPTED".equals(status) && !"DECLINED".equals(status)) throw new IllegalArgumentException("Invalid invitation status");
    }
}
