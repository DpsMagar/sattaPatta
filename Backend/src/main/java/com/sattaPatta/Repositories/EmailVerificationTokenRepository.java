package com.sattaPatta.Repositories;

import com.sattaPatta.Models.EmailVerificationToken;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    Optional<EmailVerificationToken> findByToken(String token);
    void deleteByUser(User user);
}
