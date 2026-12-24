package com.vestio.common.event.payload;

import java.util.Objects;
import java.util.UUID;

/** A store snapshot that remains displayable after the recipient loses access. */
public record StoreMemberRemovedNotificationPayload(UUID storeId, String storeName) implements NotificationPayload {
    public StoreMemberRemovedNotificationPayload {
        Objects.requireNonNull(storeId, "Store ID is required");
        Objects.requireNonNull(storeName, "Store name is required");
    }
}
