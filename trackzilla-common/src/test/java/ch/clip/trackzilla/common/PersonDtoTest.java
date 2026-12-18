package ch.clip.trackzilla.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PersonDtoTest {

    @Test
    void fullNameJoinsFirstAndLastName() {
        PersonDto p = new PersonDto(1, "Ada", "Lovelace", "DEV");
        assertEquals("Lovelace Ada", p.fullName()); // ABSICHTLICH FALSCH (Aufgabe 08)
    }

    @Test
    void fullNameToleratesMissingParts() {
        assertEquals("Ada", new PersonDto(1, "Ada", null, "DEV").fullName());
        assertEquals("", new PersonDto().fullName());
    }

    @Test
    void equalsComparesAllFields() {
        assertEquals(new PersonDto(1, "A", "B", "R"), new PersonDto(1, "A", "B", "R"));
        assertNotEquals(new PersonDto(1, "A", "B", "R"), new PersonDto(2, "A", "B", "R"));
    }

    @Test
    void emailIsOptional() {
        PersonDto p = new PersonDto(1, "Ada", "Lovelace", "DEV");
        assertEquals(null, p.getEmail());
        p.setEmail("ada@example.org");
        assertEquals("ada@example.org", p.getEmail());
    }
}
