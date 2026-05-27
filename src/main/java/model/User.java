package model;

import java.sql.Timestamp;
import java.util.List;

public class User {
    private int userId;
    private String username;
    private String passwordHash;   // lưu BCrypt hash
    private String email;
    private boolean isActive;
    private Timestamp createdAt;

    // Danh sách role (được load riêng khi cần)
    private List<Role> roles;

    // Constructors
    public User() {}

    public User(int userId, String username, String passwordHash, String email, boolean isActive, Timestamp createdAt) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<Role> getRoles() { return roles; }
    public void setRoles(List<Role> roles) { this.roles = roles; }

    // Helper
    public boolean hasRole(String roleName) {
        if (roles == null) return false;
        return roles.stream().anyMatch(r -> r.getRoleName().equalsIgnoreCase(roleName));
    }
}