package ch.clip.trackzilla.common;

import java.util.Objects;

/** Gemeinsamer Datentyp für ein Ticket. */
public class TicketDto {

    private Integer id;
    private String title;
    private String description;
    private Integer applicationId;
    private Integer personId;

    public TicketDto() {
    }

    public TicketDto(Integer id, String title, String description, Integer applicationId, Integer personId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.applicationId = applicationId;
        this.personId = personId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getApplicationId() { return applicationId; }
    public void setApplicationId(Integer applicationId) { this.applicationId = applicationId; }
    public Integer getPersonId() { return personId; }
    public void setPersonId(Integer personId) { this.personId = personId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TicketDto that)) return false;
        return Objects.equals(id, that.id) && Objects.equals(title, that.title)
                && Objects.equals(description, that.description)
                && Objects.equals(applicationId, that.applicationId) && Objects.equals(personId, that.personId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, description, applicationId, personId);
    }

    @Override
    public String toString() {
        return "TicketDto{id=" + id + ", title='" + title + "', applicationId=" + applicationId
                + ", personId=" + personId + "}";
    }
}
