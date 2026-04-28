package com.example.scenic.repository;

import com.example.scenic.entity.User;
import com.example.scenic.entity.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByPhone(String phone);

    Optional<User> findByIdentityCard(String identityCard);

    List<User> findByRole(UserRole role);
}
