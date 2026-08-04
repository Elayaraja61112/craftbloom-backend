package com.foreverbloom.repository;

import com.foreverbloom.entity.Role;
import com.foreverbloom.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);
}
