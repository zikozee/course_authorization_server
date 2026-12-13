package com.zee.courseoauth2.usermanagement.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Entity
@Table
@Getter
@Setter
@ToString
public class RolePermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private long roleId;

    @Column(name = "perm_id", nullable = false)
    private long permissionId;
}
