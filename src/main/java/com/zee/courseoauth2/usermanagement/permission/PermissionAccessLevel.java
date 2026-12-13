package com.zee.courseoauth2.usermanagement.permission;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Getter
@AllArgsConstructor
public enum PermissionAccessLevel {
    USER("DEFAULT USER ACCESS LEVEL"),
    ADMIN("DEFAULT SUPER ADMIN USER ACCESS LEVEL"),
    SYSTEM("SYSTEM ACCESS LEVEL");


    private final String description;
}
