package com.sece.eventease.repository;

import com.sece.eventease.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findByRole(String role);
    Optional<User> findFirstByRoleAndStatusNotIn(String role, Collection<String> excludedStatuses);
}
