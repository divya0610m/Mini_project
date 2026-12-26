package com.foodshare.dto;

import com.foodshare.entity.Role;
import com.foodshare.entity.User;

import java.time.Instant;

public class UserProfileDto {
    private Long id;
    private String email;
    private String fullName;
    private Role role;
    private String phone;
    private String organizationName;
    private Double latitude;
    private Double longitude;
    private String address;
    private boolean verified;
    private Double capacityKg;
    private Instant createdAt;

    public UserProfileDto() {}

    public UserProfileDto(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.fullName = user.getFullName();
        this.role = user.getRole();
        this.phone = user.getPhone();
        this.organizationName = user.getOrganizationName();
        this.latitude = user.getLatitude();
        this.longitude = user.getLongitude();
        this.address = user.getAddress();
        this.verified = user.isVerified();
        this.capacityKg = user.getCapacityKg();
        this.createdAt = user.getCreatedAt();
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

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    public Double getCapacityKg() { return capacityKg; }
    public void setCapacityKg(Double capacityKg) { this.capacityKg = capacityKg; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
