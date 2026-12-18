package ch.clip.trackzilla.common;

import jakarta.validation.constraints.NotBlank;

import java.util.Objects;

/** Gemeinsamer Datentyp für eine Person (UserManagement3 und ApplicationCatalog3). */
public class PersonDto {

    private Integer id;
    @NotBlank
    private String firstName;
    @NotBlank
    private String lastName;
    private String role;
    /** neu in 1.1.0 (optional, abwärtskompatibel) */
    private String email;

    public PersonDto() {
    }

    public PersonDto(Integer id, String firstName, String lastName, String role) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    /** Vor- und Nachname, getrennt durch ein Leerzeichen; fehlende Teile werden ausgelassen. */
    public String fullName() {
        String first = firstName == null ? "" : firstName.trim();
        String last = lastName == null ? "" : lastName.trim();
        return (first + " " + last).trim();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PersonDto that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(firstName, that.firstName)
                && Objects.equals(lastName, that.lastName) && Objects.equals(role, that.role);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, firstName, lastName, role);
    }

    @Override
    public String toString() {
        return "PersonDto{id=" + id + ", name='" + fullName() + "', role='" + role + "'}";
    }
}
