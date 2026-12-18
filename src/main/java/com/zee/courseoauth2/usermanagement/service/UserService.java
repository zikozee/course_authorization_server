package com.zee.courseoauth2.usermanagement.service;


import com.zee.courseoauth2.datatype.ErrorCodeConstants;
import com.zee.courseoauth2.datatype.MessageType;
import com.zee.courseoauth2.exception.CustomOAuth2AuthenticationException;
import com.zee.courseoauth2.oauth2errorhandler.CustomOAuth2Error;
import com.zee.courseoauth2.usermanagement.dto.ChangePasswordDto;
import com.zee.courseoauth2.usermanagement.entity.SystemUser;
import com.zee.courseoauth2.usermanagement.exception.UserServiceException;
import com.zee.courseoauth2.usermanagement.repository.SystemUserRepository;
import com.zee.courseoauth2.util.AuthUtil;
import com.zee.courseoauth2.util.CacheUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    public static final String SYSTEM_USER_CACHE_KEY  = "SYSTEM_USER_CACHE_KEY_";
    public static final String SYSTEM_USER_MANAGEMENT_CACHE_KEY  = "SYSTEM_USER_MANAGEMENT_CACHE_KEY_";
    public static final String ROLE_PERMISSION_CACHE_KEY  = "ROLE_PERMISSION_CACHE_KEY_";
    public static final String SYSTEM_USER_EMAIL_CACHE_KEY  = "SYSTEM_USER_EMAIL_CACHE_KEY_";

    private final SystemUserRepository systemUserRepository;
    private final CacheUtil cacheUtil;
    private final PasswordEncoder passwordEncoder;

    public SystemUser findByUsername(String username){

        SystemUser cachedSystemUser = cacheUtil.getData(SYSTEM_USER_CACHE_KEY + username, SystemUser.class);
        if(cachedSystemUser != null){
            return cachedSystemUser;
        }

        SystemUser systemUser = systemUserRepository.findByUsername(username)
                .orElseThrow(() -> new CustomOAuth2AuthenticationException(
                        new CustomOAuth2Error(ErrorCodeConstants.INCORRECT_USERNAME_PASSWORD,
                                "username or password is incorrect", null, HttpStatus.BAD_REQUEST)
                ));

        cacheUtil.cacheGenericData(SYSTEM_USER_CACHE_KEY + username, systemUser, false, 24, TimeUnit.HOURS);
        return systemUser;
    }


    public SystemUser findByUsernameForUserManagement(String username) {
        SystemUser cachedSystemUser = cacheUtil.getData(SYSTEM_USER_MANAGEMENT_CACHE_KEY + username, SystemUser.class);
        if(cachedSystemUser != null){
            return cachedSystemUser;
        }

        SystemUser systemUser = systemUserRepository.findByUsernameOrEmail(username, username)
                .orElseThrow(() -> new UserServiceException(MessageType.ERROR, ErrorCodeConstants.USER_NOT_FOUND, HttpStatus.BAD_REQUEST));

        cacheUtil.cacheGenericData(SYSTEM_USER_MANAGEMENT_CACHE_KEY + username, systemUser, false, 24, TimeUnit.HOURS);
        return systemUser;
    }


    public List<String> getUserPermissionsByRole(String role){
        List<String> cachedPermissions = cacheUtil.getDataList(ROLE_PERMISSION_CACHE_KEY + role, String.class);
        if(!cachedPermissions.isEmpty()){
            return  cachedPermissions;
        }

        List<String> permissions = systemUserRepository.getPermissionByRoleName(role);

        cacheUtil.cacheGenericData(ROLE_PERMISSION_CACHE_KEY + role, permissions, false, 24, TimeUnit.HOURS);
        return permissions;
    }

    public List<String> getPermissionsByUsernameOrEmail(String username){
        List<String> cachedPermissions = cacheUtil.getDataList(SYSTEM_USER_EMAIL_CACHE_KEY + username, String.class);
        if(!cachedPermissions.isEmpty()){
            return cachedPermissions;
        }

        List<String> permissions = systemUserRepository.getPermissionByUsernameOrEmail(username);

        cacheUtil.cacheGenericData(SYSTEM_USER_EMAIL_CACHE_KEY + username, permissions, false, 24, TimeUnit.HOURS);
        return permissions;
    }

    public void changePassword(@Valid ChangePasswordDto changePasswordDto, JwtAuthenticationToken jwtAuthenticationToken) {
        if(changePasswordDto.oldPassword().equals(changePasswordDto.newPassword())){
            throw new UserServiceException(MessageType.ERROR, ErrorCodeConstants.SAME_PASSW_ERROR, HttpStatus.BAD_REQUEST);
        }

        // extract
        final String username= AuthUtil.getUsernameFromJwtAuthenticationToken(jwtAuthenticationToken);
        if(username == null){
            log.info("unable to extract username");
            throw new UserServiceException(MessageType.ERROR, ErrorCodeConstants.SERVER_ERROR,
                    "unable to extract username", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // get system user
        SystemUser systemUser = this.findByUsernameForUserManagement(username);
        boolean isMatch = passwordEncoder.matches(changePasswordDto.oldPassword().trim(), systemUser.getHashPassword());

        if(!isMatch){
            throw new UserServiceException(MessageType.ERROR, ErrorCodeConstants.CREDENTIALS, HttpStatus.BAD_REQUEST);
        }else {
            cacheUtil.removeKey(SYSTEM_USER_MANAGEMENT_CACHE_KEY + username);
            String encodedPassword = passwordEncoder.encode(changePasswordDto.newPassword().trim());
            systemUser.setHashPassword(encodedPassword);
            SystemUser updatedUser = systemUserRepository.save(systemUser);
            log.info("username: {} password change successfully", updatedUser.getUsername());
        }

    }
}
