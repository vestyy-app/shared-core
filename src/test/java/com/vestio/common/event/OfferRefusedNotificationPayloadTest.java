package com.vestio.common.event;

import com.vestio.common.entity.enums.NotificationType;
import com.vestio.common.event.payload.OfferRefusedNotificationPayload;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class OfferRefusedNotificationPayloadTest {
    @Test
    void preservesTheBuyerNotificationContract() {
        JsonMapper mapper = JsonMapper.builder().build();
        OfferRefusedNotificationPayload payload = new OfferRefusedNotificationPayload(UUID.randomUUID(),
                new BigDecimal("125.50"), "MAD", "Sage Studio", "Linen shirt");
        Map<String, Object> values = payload.toMap(mapper);
        assertEquals(payload.offerId().toString(), values.get("offerId"));
        assertEquals("Sage Studio", values.get("ownerName"));
        assertEquals("Linen shirt", values.get("listingTitle"));
        assertEquals("MAD", values.get("currency"));
        assertEquals(0, new BigDecimal(values.get("amount").toString()).compareTo(payload.amount()));
        assertEquals(payload, mapper.convertValue(values, OfferRefusedNotificationPayload.class));
        assertEquals("\"offer-refused\"", mapper.writeValueAsString(NotificationType.OFFER_REFUSED));
        assertEquals(NotificationType.OFFER_REFUSED, mapper.readValue("\"offer-refused\"", NotificationType.class));
    }

    @Test
    void rejectsIncompleteOrInvalidRefusalDetails() {
        UUID id = UUID.randomUUID();
        assertThrows(NullPointerException.class, () -> new OfferRefusedNotificationPayload(null, BigDecimal.ONE, "MAD", "Seller", "Shirt"));
        assertThrows(NullPointerException.class, () -> new OfferRefusedNotificationPayload(id, BigDecimal.ONE, "MAD", null, "Shirt"));
        assertThrows(IllegalArgumentException.class, () -> new OfferRefusedNotificationPayload(id, BigDecimal.ZERO, "MAD", "Seller", "Shirt"));
        assertThrows(IllegalArgumentException.class, () -> new OfferRefusedNotificationPayload(id, BigDecimal.ONE, "INVALID", "Seller", "Shirt"));
    }
}
