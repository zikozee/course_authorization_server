package com.zee.courseoauth2.service;


import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.dto.CustomUser;
import com.zee.courseoauth2.exception.CustomOAuth2AuthenticationException;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import com.zee.courseoauth2.usermanagement.entity.SystemUser;
import com.zee.courseoauth2.usermanagement.repository.SystemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @dev : Ezekiel Eromosei
 * @date : 28 Nov, 2026
 */

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final PasswordEncoder passwordEncoder;
    private final SystemRepository systemRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {


        SystemUser user1 = new SystemUser();
        user1.setId(1L);
        user1.setUsername("user");
        user1.setHashPassword(passwordEncoder.encode("password"));
        user1.setRole("Regular");
        user1.setEnabled(true);
        user1.setLocked(false);
        user1.setFullName("Zee Zee");
        user1.setEmail("test@test.com");

        //        return systemRepository.findByUsername(username)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        List<SystemUser> users = List.of(user1);
        SystemUser systemUser = users.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElseThrow(() ->
                        new CustomOAuth2AuthenticationException(
                                new CustomOAuth2Error(ErrorCodeConstants.INCORRECT_USERNAME_PASSWORD, "username or password is incorrect", null,  HttpStatus.BAD_REQUEST))
                );


        if(systemUser.isLocked()){
            throw new LockedException("User is locked");
        }

        return new CustomUser(
          systemUser.getId(),
                systemUser.getFullName(),
                systemUser.getRole(),
                systemUser.getEmail(),
                systemUser.getUsername(),
                systemUser.getHashPassword(),
                systemUser.isEnabled(),
                systemUser.isLocked(),
                Stream.of("coder")
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toSet())
        );

    }
}
