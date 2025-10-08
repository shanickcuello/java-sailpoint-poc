package com.shanick.santander.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "identities")
public class Identity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String department;
    private IdentityStatus status = IdentityStatus.ACTIVE;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Identity(){};

    public Identity(String employeeId, String firstName, String lastName, String email, String department){
        this.employeeId = employeeId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.department = department;
    }
    public void setId(String id) { this.id = id; }
    public String getId() {
        return id;
    }
    public String getEmployeeId() {
        return employeeId;
    }
    public String getFirstName() {
        return firstName;
    }
    public String getLastName() {
        return lastName;
    }
    public String getEmail() {
        return email;
    }
    public String getDepartment() {
        return department;
    }
    public IdentityStatus getStatus() {
        return status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
