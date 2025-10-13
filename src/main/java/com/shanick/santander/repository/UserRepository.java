package com.shanick.santander.repository;

import com.shanick.santander.model.User;
import com.shanick.santander.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    List<User> findByRole(UserRole role);
    
    List<User> findByIsActive(Boolean isActive);
    
    List<User> findByRoleAndIsActive(UserRole role, Boolean isActive);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
}