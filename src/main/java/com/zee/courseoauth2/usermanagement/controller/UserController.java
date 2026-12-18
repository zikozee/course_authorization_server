package com.zee.courseoauth2.usermanagement.controller;


import com.zee.courseoauth2.datatype.MessageType;
import com.zee.courseoauth2.dto.ApiResponse;
import com.zee.courseoauth2.usermanagement.dto.ChangePasswordDto;
import com.zee.courseoauth2.usermanagement.permission.user.UserPermission;
import com.zee.courseoauth2.usermanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @dev : Ezekiel Eromosei
 * @date : 18 Dec, 2026
 */

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(path = "user", produces = MediaType.APPLICATION_JSON_VALUE)
public class UserController {

    private final UserService userService;

    @PreAuthorize(value = "hasAuthority('" +UserPermission.CHANGE_PASSWORD+ "')")
    @PostMapping(path = "change-password", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Map<String, String>>> changePassword(
            @Valid @RequestBody ChangePasswordDto changePasswordDto,
            JwtAuthenticationToken jwtAuthenticationToken){
        userService.changePassword(changePasswordDto, jwtAuthenticationToken);

        return new ResponseEntity<>(
                ApiResponse.<Map<String, String>>builder()
                        .successful(true)
                        .messageType(MessageType.SUCCESS)
                        .data(Map.of("message", "password changed successfully"))
                        .build(),
                HttpStatus.OK
        );

    }
}
