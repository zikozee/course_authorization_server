package com.zee.courseoauth2.usermanagement.service;


import com.zee.courseoauth2.usermanagement.entity.Permission;
import com.zee.courseoauth2.usermanagement.permission.CreatePermissionDto;
import com.zee.courseoauth2.usermanagement.permission.PermissionAccessLevel;
import com.zee.courseoauth2.usermanagement.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @dev : Ezekiel Eromosei
 * @date : 10 Dec, 2026
 */

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository repository;

    public void save(CreatePermissionDto permissionDto){
        Permission permission = new Permission();
        permission.setPermissionName(permissionDto.permission());
        permission.setDescription(permissionDto.description());
        permission.setPermissionAccessLevel(permissionDto.permissionAccessLevel());

        repository.save(permission);
    }

    public boolean existsByPermissionName(String permissionName){
        return repository.existsByPermissionName(permissionName);
    }

    public List<Permission> findAll(){
        return repository.findAll();
    }

    public List<Permission> findPermissionByAccessLevel(PermissionAccessLevel accessLevel){
        return repository.findPermissionByPermissionAccessLevel(accessLevel);
    }






}
