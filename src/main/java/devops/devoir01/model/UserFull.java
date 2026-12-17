package devops.devoir01.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "users")
public class UserFull {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String title;
    private String firstName;
    private String lastName;

    @Column(nullable = false, updatable = false)
    private String email;

    private String organization;
    private LocalDate dateOfBirth;
    private Instant registerDate;
    private String phone;

    @Lob
    private String picture;

    @Embedded
    private Location location;

    @PrePersist
    public void onCreate() {
        registerDate = Instant.now();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public Instant getRegisterDate() { return registerDate; }
    public void setRegisterDate(Instant registerDate) { this.registerDate = registerDate; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPicture() { return picture; }
    public void setPicture(String picture) { this.picture = picture; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
}
