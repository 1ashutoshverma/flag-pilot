package com.flagpilot.flagpilot_server.entity;

import com.flagpilot.flagpilot_server.utils.enums.UserRoles;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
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

    @NotBlank(message = "Name cannot be blank")
    private String name;

    @NotBlank(message = "Email cannot be blank")
    @Column(unique = true)
    private String email;

    @NotNull(message = "Role cannot be blank")
    @Enumerated(EnumType.STRING)
    private UserRoles role;

    @NotBlank(message = "Password cannot be blank")
    private String password;

    private boolean isActive = true;

    private boolean isDeleted = false;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

}
