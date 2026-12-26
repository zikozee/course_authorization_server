package com.zee.courseoauth2.controller;


import com.zee.courseoauth2.datatype.MessageType;
import com.zee.courseoauth2.dto.ApiResponse;
import com.zee.courseoauth2.dto.ClientResponse;
import com.zee.courseoauth2.service.ClientService;
import com.zee.courseoauth2.usermanagement.permission.system.SystemPermission;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @dev : Ezekiel Eromosei
 * @date : 26 Dec, 2026
 */

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "clients")
public class ClientController {

    private final ClientService clientService;


    @PreAuthorize(value = "hasAuthority('"+ SystemPermission.SYSTEM_ACCESS +"')")
    @GetMapping(path = "all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<ClientResponse>> getAllClients() {
        return new ResponseEntity<>(
                ApiResponse.<ClientResponse>builder()
                        .successful(true)
                        .messageType(MessageType.SUCCESS)
                        .data(clientService.getAllClients())
                        .build(),
                HttpStatus.OK
        );
    }
}
