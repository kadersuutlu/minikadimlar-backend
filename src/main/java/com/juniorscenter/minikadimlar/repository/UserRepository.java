package com.juniorscenter.minikadimlar.repository;

import com.juniorscenter.minikadimlar.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUserName(String userName);
    boolean existsByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    java.util.Optional<User> findByEmail(String email);
}
