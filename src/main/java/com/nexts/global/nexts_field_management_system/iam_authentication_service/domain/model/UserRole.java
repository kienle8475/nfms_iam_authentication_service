package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "iam_user_roles", schema = "iam")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRole {
    
    @EmbeddedId
    private UserRoleId id;
    
    @Embeddable
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserRoleId implements Serializable {
        
        @Column(name = "user_id")
        private Long userId;
        
        @Column(name = "role_id")
        private Long roleId;
        
        @Column(name = "project_id")
        private Long projectId;
    }
    
    // Convenience methods
    public Long getUserId() {
        return id != null ? id.getUserId() : null;
    }
    
    public void setUserId(Long userId) {
        if (id == null) {
            id = new UserRoleId();
        }
        id.setUserId(userId);
    }
    
    public Long getRoleId() {
        return id != null ? id.getRoleId() : null;
    }
    
    public void setRoleId(Long roleId) {
        if (id == null) {
            id = new UserRoleId();
        }
        id.setRoleId(roleId);
    }
    
    public Long getProjectId() {
        return id != null ? id.getProjectId() : null;
    }
    
    public void setProjectId(Long projectId) {
        if (id == null) {
            id = new UserRoleId();
        }
        id.setProjectId(projectId);
    }
}