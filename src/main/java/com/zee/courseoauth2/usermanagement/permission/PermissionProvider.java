package com.zee.courseoauth2.usermanagement.permission;


import java.util.Set;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

public interface PermissionProvider {
    Set<CreatePermissionDto> provide();
}
