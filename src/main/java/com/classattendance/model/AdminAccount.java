package com.classattendance.model;

/**
 * Core contract (Section 4 of SPINE_PRD.md). One row for the single president (OD-2).
 *
 * <p>{@code passwordHash} always holds a BCrypt hash, never plain text (OD-4). Deliberately no
 * {@code toString()}, so the hash cannot end up in logs.
 */
public class AdminAccount {

    private Long id;
    private String username;
    private String passwordHash;
    private AdminRole role;
    private boolean active;

    public AdminAccount() {
    }

    public AdminAccount(Long id, String username, String passwordHash, AdminRole role, boolean active) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public AdminRole getRole() { return role; }
    public void setRole(AdminRole role) { this.role = role; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
