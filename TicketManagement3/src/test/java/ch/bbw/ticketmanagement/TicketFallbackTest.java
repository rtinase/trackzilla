package ch.bbw.ticketmanagement;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Unit-Test ohne Spring-Kontext: ruft die Fallback-Methode von getTicket direkt auf (läuft in der CI mit verify). */
class TicketFallbackTest {

    @Test
    void fallbackReturnsReplacementTicketWithRequestedId() {
        TicketRestController controller = new TicketRestController();

        Ticket ticket = controller
                .getFallbackTicket(7, new RuntimeException("user-management-service down"))
                .block();

        assertNotNull(ticket);
        assertEquals(7, ticket.getId());
        assertEquals("Fallback Ticket", ticket.getTitle());
        assertEquals("Service temporarily unavailable", ticket.getDescription());
    }
}
