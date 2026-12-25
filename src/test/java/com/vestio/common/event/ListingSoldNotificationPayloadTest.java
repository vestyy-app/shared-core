package com.vestio.common.event;

import com.vestio.common.entity.enums.NotificationType;
import com.vestio.common.event.payload.ListingSoldNotificationPayload;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

class ListingSoldNotificationPayloadTest {
    @Test
    void preservesTheListingSoldNotificationContract() {
        JsonMapper mapper = JsonMapper.builder().build();
        ListingSoldNotificationPayload payload = new ListingSoldNotificationPayload("Linen shirt");
        Map<String, Object> values = payload.toMap(mapper);
        assertEquals(Map.of("listingTitle", "Linen shirt"), values);
        assertEquals("{\"listingTitle\":\"Linen shirt\"}", mapper.writeValueAsString(payload));
        assertEquals(payload, mapper.convertValue(values, ListingSoldNotificationPayload.class));
        assertEquals("\"listing-sold\"", mapper.writeValueAsString(NotificationType.LISTING_SOLD));
        assertEquals(NotificationType.LISTING_SOLD, mapper.readValue("\"listing-sold\"", NotificationType.class));
    }

    @Test
    void rejectsMissingListingTitle() {
        assertThrows(NullPointerException.class, () -> new ListingSoldNotificationPayload(null));
    }
}
