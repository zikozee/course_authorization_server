package com.zee.courseoauth2.service;


import com.zee.courseoauth2.dto.CustomUser;
import com.zee.courseoauth2.usermanagement.entity.SystemUser;
import com.zee.courseoauth2.usermanagement.service.UserService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

/**
 * @dev : Ezekiel Eromosei
 * @date : 28 Nov, 2026
 */

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {

        SystemUser systemUser = userService.findByUsername(username);


        return new CustomUser(
          systemUser.getId(),
                systemUser.getFullName(),
                systemUser.getRole(),
                systemUser.getEmail(),
                systemUser.getUsername(),
                systemUser.getHashPassword(),
                systemUser.isEnabled(),
                systemUser.isLocked(),
                Collections.emptyList()
        );

    }
}
