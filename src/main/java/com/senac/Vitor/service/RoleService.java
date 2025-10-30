package com.senac.Vitor.service;

import com.senac.Vitor.entity.Role;
import com.senac.Vitor.entity.RoleName;
import com.senac.Vitor.repository.RoleRepository;
import org.springframework.stereotype.Service;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public Role getRolesByName(RoleName roleName){
        return roleRepository.findByName(roleName).orElse(null);
    }
}
