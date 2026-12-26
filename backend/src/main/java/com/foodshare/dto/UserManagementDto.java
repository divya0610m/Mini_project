package com.foodshare.dto;

import com.foodshare.entity.Role;
import com.foodshare.entity.User;

import java.time.Instant;

public class UserManagementDto {
    private Long id;
    private String email;
    private String fullName;
    private Role role;
    private String phone;
    private String organizationName;
    private String address;
    private Double latitude;
    private Double longitude;
    private boolean verified;
    private Double capacityKg;
    private Instant createdAt;

    public UserManagementDto() {}

    public UserManagementDto(User u) {
        this.id = u.getId();
        this.email = u.getEmail();
        this.fullName = u.getFullName();
        this.role = u.getRole();
        this.phone = u.getPhone();
        this.organizationName = u.getOrganizationName();
        this.address = u.getAddress();
        this.latitude = u.getLatitude();
        this.longitude = u.getLongitude();
        this.verified = u.isVerified();
        this.capacityKg = u.getCapacityKg();
        this.createdAt = u.getCreatedAt();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public Double getCapacityKg() { return capacityKg; }
    public void setCapacityKg(Double capacityKg) { this.capacityKg = capacityKg; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
