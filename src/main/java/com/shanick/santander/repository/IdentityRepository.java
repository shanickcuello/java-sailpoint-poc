package com.shanick.santander.repository;

import com.shanick.santander.model.Identity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IdentityRepository extends JpaRepository<Identity, String> {
    boolean existsByEmployeeId(String employeeId);
}