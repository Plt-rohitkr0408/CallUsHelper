package com.homefix.HomeFix.repository;

import com.homefix.HomeFix.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {
    User findByEmail(String email);
    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String Number);
}
