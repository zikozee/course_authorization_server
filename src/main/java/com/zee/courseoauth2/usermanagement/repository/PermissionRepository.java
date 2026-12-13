package com.zee.courseoauth2.usermanagement.repository;


import com.zee.courseoauth2.usermanagement.entity.Permission;
import com.zee.courseoauth2.usermanagement.permission.PermissionAccessLevel;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Repository
public interface PermissionRepository extends ListCrudRepository<Permission, Long> {
    boolean existsByPermissionName(String permissionName);
    List<Permission> findPermissionByPermissionAccessLevel(PermissionAccessLevel permissionAccessLevel);
}
