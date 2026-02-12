package com.sattaPatta.Repositories;

import com.sattaPatta.Models.TokenWallet;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TokenWalletRepository extends JpaRepository<TokenWallet, Long> {

    Optional<TokenWallet> findByUser(User user);

    @Query("SELECT tw FROM TokenWallet tw WHERE tw.user.id IN :userIds")
    List<TokenWallet> findByUserIds(@Param("userIds") Collection<Long> userIds);
}

