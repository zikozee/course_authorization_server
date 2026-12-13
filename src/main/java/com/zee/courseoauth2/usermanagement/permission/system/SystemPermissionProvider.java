package com.zee.courseoauth2.usermanagement.permission.system;


import com.zee.courseoauth2.usermanagement.permission.CreatePermissionDto;
import com.zee.courseoauth2.usermanagement.permission.PermissionProvider;
import com.zee.courseoauth2.usermanagement.permission.user.UserPermissionSource;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Component
public class SystemPermissionProvider implements PermissionProvider {
    @Override
    public Set<CreatePermissionDto> provide() {
        return Arrays.stream(SystemPermissionSource.values())
                .map(permission ->
                        new CreatePermissionDto(
                                permission.getPermission(),
                                permission.getDescription(),
                                permission.getPermissionAccessLevel()
                        ))
                .collect(Collectors.toSet());
    }
}
