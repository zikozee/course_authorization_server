package com.zee.courseoauth2.usermanagement.permission.payment;


import com.zee.courseoauth2.usermanagement.permission.PermissionAccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Getter
@AllArgsConstructor
public enum PaymentPermissionSource {

    INITIATE(PaymentPermission.INITIATE,  "initiate user payment", PermissionAccessLevel.USER),
    STATUS(PaymentPermission.STATUS,  "view users payment status", PermissionAccessLevel.USER);

    private final String permission;
    private final String description;
    private final PermissionAccessLevel permissionAccessLevel;
}
