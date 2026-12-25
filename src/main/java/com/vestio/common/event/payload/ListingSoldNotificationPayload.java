package com.vestio.common.event.payload;

import java.util.Objects;

/** Sold notice delivered when an available listing becomes sold. */
public record ListingSoldNotificationPayload(String listingTitle) implements NotificationPayload {
    public ListingSoldNotificationPayload {
        Objects.requireNonNull(listingTitle, "Listing title is required");
    }
}
