package com.vestio.common.event;

import com.vestio.common.event.payload.StoreInvitationNotificationPayload;
import java.util.Objects;
import java.util.UUID;

/** Immutable committed response snapshot; delivery must not reread a later invitation revision. */
public record StoreInvitationRespondedEvent(UUID inviterId, UUID recipientId, StoreInvitationNotificationPayload payload) {
    public StoreInvitationRespondedEvent {
        Objects.requireNonNull(inviterId);
        Objects.requireNonNull(recipientId);
        Objects.requireNonNull(payload);
        if ("PENDING".equals(payload.status())) throw new IllegalArgumentException("An invitation response must be final");
    }
}
