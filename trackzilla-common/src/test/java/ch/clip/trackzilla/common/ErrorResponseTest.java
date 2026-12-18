package ch.clip.trackzilla.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErrorResponseTest {

    @Test
    void constructorSetsFieldsAndTimestamp() {
        long before = System.currentTimeMillis();
        ErrorResponse e = new ErrorResponse(404, "Not Found", "Ticket 7 existiert nicht");
        assertEquals(404, e.getStatus());
        assertEquals("Not Found", e.getError());
        assertEquals("Ticket 7 existiert nicht", e.getMessage());
        assertTrue(e.getTimestamp() >= before);
    }
}
