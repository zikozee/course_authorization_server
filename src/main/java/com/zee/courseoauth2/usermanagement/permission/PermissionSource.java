package com.zee.courseoauth2.usermanagement.permission;


/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

public interface PermissionSource {
    String getPermission();
    String getDescription();
    PermissionAccessLevel getPermissionAccessLevel();
}
