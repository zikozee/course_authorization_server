package com.zee.courseoauth2.usermanagement.repository;


import com.zee.courseoauth2.usermanagement.entity.SystemUser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @dev : Ezekiel Eromosei
 * @date : 02 Dec, 2026
 */

@Repository
public interface SystemUserRepository extends CrudRepository<SystemUser, Long> {
    Optional<SystemUser> findByUsername(String username);

    Optional<SystemUser> findByUsernameOrEmail(String username, String email);

    @Query(nativeQuery = true, value = """
        SELECT p.NAME FROM PERMISSION p WHERE p.ID IN (
                SELECT rp.PERM_ID FROM ROLE_PERMISSION rp
                INNER JOIN ROLE r ON rp.ROLE_ID = r.ID WHERE r.NAME=?1)
        """)
    List<String> getPermissionByRoleName(String role);


    @Query(nativeQuery = true, value = """
        SELECT p.NAME FROM users u
            INNER JOIN ROLE r ON r.NAME = u.ROLE
            INNER JOIN ROLE_PERMISSION rp ON rp.ROLE_ID = r.ID
            INNER JOIN PERMISSION p ON P.ID = rp.PERM_ID
            WHERE u.USERNAME = :usernameOrEmail
            OR u.EMAIL = :usernameOrEmail
    """)
    List<String> getPermissionByUsernameOrEmail(@Param("usernameOrEmail") String usernameOrEmail);
}
