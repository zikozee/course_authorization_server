package com.zee.courseoauth2.usermanagement.entity;


import com.zee.courseoauth2.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Entity
@Table(name = "role", indexes = {
        @Index(name = "idx_role_name", columnList = "name")
})
@Getter
@Setter
@ToString
public class Role extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", length = 50, nullable = false, unique = true)
    private String roleName;

    @Column(length = 100)
    private String description;
}
