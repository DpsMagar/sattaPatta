package com.sattaPatta.Repositories;

import com.sattaPatta.Models.PasswordResetToken;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);

    @Query("""
            select token
            from PasswordResetToken token
            where token.user.phone = :phone
            order by token.id desc
            """)
    List<PasswordResetToken> findByUserPhoneLatestFirst(@Param("phone") String phone);

    void deleteByUser(User user);
}
