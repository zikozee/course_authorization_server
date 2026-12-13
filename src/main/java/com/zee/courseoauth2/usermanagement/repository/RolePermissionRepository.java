package com.zee.courseoauth2.usermanagement.repository;


import com.zee.courseoauth2.usermanagement.entity.RolePermission;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Repository
public interface RolePermissionRepository extends CrudRepository<RolePermission, Long> {

    boolean existsByRoleIdAndPermissionId(long roleId, long permissionId);
}
