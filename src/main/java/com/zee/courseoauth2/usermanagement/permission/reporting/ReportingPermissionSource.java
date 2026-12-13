package com.zee.courseoauth2.usermanagement.permission.reporting;


import com.zee.courseoauth2.usermanagement.permission.PermissionAccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Getter
@AllArgsConstructor
public enum ReportingPermissionSource {

    VIEW_PAYMENT(ReportingPermission.VIEW_PAYMENT,  "view user payments", PermissionAccessLevel.USER),
    VIEW_USERS(ReportingPermission.VIEW_USERS,  "view users", PermissionAccessLevel.USER);

    private final String permission;
    private final String description;
    private final PermissionAccessLevel permissionAccessLevel;
}
