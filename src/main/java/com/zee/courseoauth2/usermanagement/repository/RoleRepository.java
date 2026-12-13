package com.zee.courseoauth2.usermanagement.repository;


import com.zee.courseoauth2.usermanagement.entity.Role;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Repository
public interface RoleRepository extends CrudRepository<Role, Long> {
    Optional<Role> findRoleByRoleName(String roleName);
}
