package com.hotel.operations.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "guests", uniqueConstraints = { @UniqueConstraint(name = "uk_guest_code", columnNames = "guest_code"), @UniqueConstraint(name = "uk_guest_identity", columnNames = {"identity_type", "identity_reference"}) })
public class Guest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "guest_code", nullable = false, length = 30) private String guestCode;
    @Column(name = "full_name", nullable = false, length = 120) private String fullName;
    @Column(length = 30) private String phone;
    @Column(length = 120) private String email;
    @Column(length = 300) private String address;
    @Column(name = "identity_type", nullable = false, length = 50) private String identityType;
    @Column(name = "identity_reference", nullable = false, length = 80) private String identityReference;
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getGuestCode() { return guestCode; } public void setGuestCode(String guestCode) { this.guestCode = guestCode; }
    public String getFullName() { return fullName; } public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; } public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
    public String getAddress() { return address; } public void setAddress(String address) { this.address = address; }
    public String getIdentityType() { return identityType; } public void setIdentityType(String identityType) { this.identityType = identityType; }
    public String getIdentityReference() { return identityReference; } public void setIdentityReference(String identityReference) { this.identityReference = identityReference; }
}
