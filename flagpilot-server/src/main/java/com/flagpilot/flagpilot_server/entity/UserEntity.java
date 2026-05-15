package com.flagpilot.flagpilot_server.entity;

import com.flagpilot.flagpilot_server.utils.enums.Permission;
import com.flagpilot.flagpilot_server.utils.enums.UserRoles;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @Id
    @GenericGenerator(
            name = "user_id",
            strategy = "com.flagpilot.flagpilot_server.utils.UniqueIdGenerator"
    )
    @GeneratedValue(generator = "user_id")
    private String id;

    @Column(unique = true)
    private String username;

    @NotNull(message = "Role cannot be blank")
    @Enumerated(EnumType.STRING)
    private UserRoles role;

    @NotBlank(message = "Password cannot be blank")
    private String password;

    private boolean isActive = true;

    private boolean isDeleted = false;

    private boolean isPasswordChangeRequired = true;

    private int failedLoginAttempts = 0;

    private LocalDateTime lockedUntil;

    @Enumerated(EnumType.STRING)
    private Permission permission = Permission.NONE;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

}
