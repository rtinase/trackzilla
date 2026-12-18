package ch.bbw.bugtracker;

import ch.clip.trackzilla.common.PersonDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "app")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "app_id")
    private Integer id;

    @Column(name = "app_name", nullable = false)
    private String name;

    @Column(length = 2000, nullable = false)
    private String description;
    @Column(name = "owner_id", nullable = false)
    private Integer owner_id;

    /** Besitzer als gemeinsamer PersonDto (nicht persistiert, Teil von trackzilla-common). */
    @Transient
    private PersonDto owner = new PersonDto();

    public Application() {
    }

    public Application(String name, Integer owner_id,
                       String description) {
        this.id = id;
        this.name = name;
        this.owner_id = owner_id;
        this.description = description;
    }
    public Application(String name, Integer owner_id,
                       String description, String ownerName, String ownerRole) {
        this.id = id;
        this.name = name;
        this.owner_id = owner_id;
        this.description = description;
        setOwnerRole(ownerRole);
        setOwnerName(ownerName);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getOwnerId() {
        return owner_id;
    }

    public void setOwnerId(Integer owner) {
        this.owner_id = owner;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {

        this.description = description;
    }

    @Override
    public String toString() {
        return "Application{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", owner=" + owner_id +
                ", ownerName='" + getOwnerName() + '\'' +
                ", description='" + description + '\'' +
                '}';
    }

    @JsonIgnore
    public PersonDto getOwner() {
        return owner;
    }

    public void setOwner(PersonDto owner) {
        this.owner = owner;
    }

    // REST-Antwort unverändert: weiterhin "ownerName" und "ownerRole" als Strings
    public void setOwnerName(String name) {
        String[] parts = name == null ? new String[0] : name.trim().split("\\s+", 2);
        owner.setFirstName(parts.length > 0 ? parts[0] : null);
        owner.setLastName(parts.length > 1 ? parts[1] : null);
    }

    public String getOwnerName() {
        return owner.fullName().isEmpty() ? null : owner.fullName();
    }

    public void setOwnerRole(String role) {
        owner.setRole(role);
    }

    public String getOwnerRole() {
        return owner.getRole();
    }
}
