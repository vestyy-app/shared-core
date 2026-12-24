package com.vestio.common.event;

import com.vestio.common.entity.enums.NotificationType;
import com.vestio.common.event.payload.StoreMemberRemovedNotificationPayload;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class StoreMemberRemovedNotificationPayloadTest {
    @Test
    void snapshotsStoreIdentityWithoutGrantingAccess() {
        JsonMapper mapper = JsonMapper.builder().build();
        StoreMemberRemovedNotificationPayload payload = new StoreMemberRemovedNotificationPayload(UUID.randomUUID(), "Former Store");
        Map<String, Object> values = payload.toMap(mapper);
        assertEquals(payload.storeId().toString(), values.get("storeId"));
        assertEquals("Former Store", values.get("storeName"));
        assertEquals(payload, mapper.convertValue(values, StoreMemberRemovedNotificationPayload.class));
        assertEquals("\"store-member-removed\"", mapper.writeValueAsString(NotificationType.STORE_MEMBER_REMOVED));
        assertThrows(NullPointerException.class, () -> new StoreMemberRemovedNotificationPayload(null, "Store"));
    }
}
