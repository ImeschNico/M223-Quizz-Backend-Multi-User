package com.wiss.quizbackend.repository;


import com.wiss.quizbackend.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    //Custom Query Methods für User Management
    Optional<AppUser> findByUsername(String username);
    Optional<AppUser> findByEmail(String email);

    //Für Login Validation
    Optional<AppUser> findByEmailAndPassword(String email, String password);

    //Prüfung ob der Username bereits verwednet wird
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

}
