package com.vestio.common.event;

import com.vestio.common.entity.Notification;
import com.vestio.common.entity.enums.NotificationType;
import com.vestio.common.event.payload.StoreInvitationNotificationPayload;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class StoreInvitationEventContractTest {
    @Test void pendingInvitationUsesTheSharedNotificationEnvelope() {
        var mapper = JsonMapper.builder().build();
        var payload = new StoreInvitationNotificationPayload(UUID.randomUUID(), UUID.randomUUID(), "Sage", "sage", "Nora", "Jane", "EDITOR", "PENDING");
        assertEquals("MANAGER", payload.role()); // Old queued notifications follow the migrated role.
        var notification = Notification.builder().id(UUID.randomUUID()).userId(UUID.randomUUID())
                .type(NotificationType.STORE_INVITATION_SENT).createdAt(Instant.now()).payload(payload.toMap(mapper)).build();
        var json = mapper.valueToTree(Event.notification(notification, mapper));
        assertEquals("notification", json.get("type").asString());
        assertEquals("store-invitation-sent", json.get("payload").get("type").asString());
        assertEquals(payload, mapper.convertValue(json.get("payload").get("payload"), StoreInvitationNotificationPayload.class));
        assertEquals(notification.getId().toString(), json.get("id").asString());
    }
    @Test void responseEventsKeepTheCommittedStatusSnapshot() {
        var payload = new StoreInvitationNotificationPayload(UUID.randomUUID(), UUID.randomUUID(), "Sage", "sage", "Nora", "Jane", "EDITOR", "DECLINED");
        var event = new StoreInvitationRespondedEvent(UUID.randomUUID(), UUID.randomUUID(), payload);
        assertEquals("DECLINED", event.payload().status());
        var pending = new StoreInvitationNotificationPayload(payload.invitationId(), payload.storeId(), "Sage", "sage", "Nora", "Jane", "EDITOR", "PENDING");
        assertThrows(IllegalArgumentException.class, () -> new StoreInvitationRespondedEvent(event.inviterId(), event.recipientId(), pending));
    }

    @Test void onlyTheThreeInvitationStatesAndManagerInvitationsAreAccepted() {
        for (String status : new String[] {"PENDING", "ACCEPTED", "DECLINED"}) {
            assertDoesNotThrow(() -> new StoreInvitationNotificationPayload(UUID.randomUUID(), UUID.randomUUID(), "Sage", "sage", "Nora", "Jane", "MANAGER", status));
        }
        assertThrows(IllegalArgumentException.class, () -> new StoreInvitationNotificationPayload(UUID.randomUUID(), UUID.randomUUID(), "Sage", "sage", "Nora", "Jane", "OWNER", "PENDING"));
        assertThrows(IllegalArgumentException.class, () -> new StoreInvitationNotificationPayload(UUID.randomUUID(), UUID.randomUUID(), "Sage", "sage", "Nora", "Jane", "EDITOR", "CANCELLED"));
    }
}
