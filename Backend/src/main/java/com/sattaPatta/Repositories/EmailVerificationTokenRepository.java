package com.sattaPatta.Repositories;

import com.sattaPatta.Models.EmailVerificationToken;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {
    Optional<EmailVerificationToken> findByToken(String token);

    @Query("""
            select token
            from EmailVerificationToken token
            where lower(token.user.email) = lower(:email)
            order by token.id desc
            """)
    List<EmailVerificationToken> findByUserEmailLatestFirst(@Param("email") String email);

    void deleteByUser(User user);
}
