package com.smartcourier.auth.repository;

import com.smartcourier.auth.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {

    Optional<User> findByEmailIgnoreCase(String email);

    List<User> findAllByOrderByCreatedAtDesc();
}
