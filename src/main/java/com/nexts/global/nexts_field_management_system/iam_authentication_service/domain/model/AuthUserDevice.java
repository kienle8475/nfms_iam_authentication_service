package com.nexts.global.nexts_field_management_system.iam_authentication_service.domain.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "auth_user_devices", schema = "auth")
public class AuthUserDevice {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @Column(name = "device_info")
  private String deviceInfo;

  @Column(name = "ip_address")
  private String ipAddress;

  @Column(name = "last_active")
  private LocalDateTime lastActive;

  @Column(name = "created_at")
  private LocalDateTime createdAt;
}