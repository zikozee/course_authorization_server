package com.zee.courseoauth2.usermanagement.permission.user;


import com.zee.courseoauth2.usermanagement.permission.PermissionAccessLevel;
import com.zee.courseoauth2.usermanagement.permission.PermissionSource;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Getter
@AllArgsConstructor
public enum UserPermissionSource implements PermissionSource {

    CHANGE_PASSWORD(UserPermission.CHANGE_PASSWORD, "change permission", PermissionAccessLevel.USER);

    private final String permission;
    private final String description;
    private final PermissionAccessLevel permissionAccessLevel;


}
