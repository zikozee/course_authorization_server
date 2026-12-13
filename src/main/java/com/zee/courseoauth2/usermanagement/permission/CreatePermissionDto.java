package com.zee.courseoauth2.usermanagement.permission;


/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

public record CreatePermissionDto(
        String permission,
        String description,
        PermissionAccessLevel permissionAccessLevel
) {
}
