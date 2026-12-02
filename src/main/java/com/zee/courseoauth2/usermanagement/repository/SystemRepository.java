package com.zee.courseoauth2.usermanagement.repository;


import com.zee.courseoauth2.usermanagement.entity.SystemUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * @dev : Ezekiel Eromosei
 * @date : 02 Dec, 2026
 */

@Repository
public interface SystemRepository extends CrudRepository<SystemUser, Long> {
    Optional<SystemUser> findByUsername(String username);
}
