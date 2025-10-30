package com.senac.Vitor.repository;

import com.senac.Vitor.entity.Role;
import com.senac.Vitor.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByName (RoleName name);
}
