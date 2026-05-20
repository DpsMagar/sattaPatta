package com.sattaPatta.Repositories;

import com.sattaPatta.Models.PhoneVerificationToken;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PhoneVerificationTokenRepository extends JpaRepository<PhoneVerificationToken, Long> {
    Optional<PhoneVerificationToken> findByToken(String token);

    @Query("""
            select token
            from PhoneVerificationToken token
            where token.user.phone = :phone
            order by token.id desc
            """)
    List<PhoneVerificationToken> findByUserPhoneLatestFirst(@Param("phone") String phone);

    void deleteByUser(User user);
}
