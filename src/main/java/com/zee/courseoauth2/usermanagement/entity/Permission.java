package com.zee.courseoauth2.usermanagement.entity;


import com.zee.courseoauth2.entity.BaseEntity;
import com.zee.courseoauth2.usermanagement.permission.PermissionAccessLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Entity
@Table(name = "permission", indexes = {
        @Index(name = "idx_permission_name", columnList = "name")
})
@Getter
@Setter
@ToString
public class Permission extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 100, nullable = false, unique = true)
    private String permissionName;

    @Column(length = 100)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "access_level", nullable = false)
    private PermissionAccessLevel permissionAccessLevel;
}
