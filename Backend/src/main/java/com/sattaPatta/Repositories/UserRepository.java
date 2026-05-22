package com.sattaPatta.Repositories;

import com.sattaPatta.DTO.Admin.UserListing;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {


    boolean existsByUsername(String username);
    boolean existsByPhone(String phone);

    Optional<User> findByPhone(String phone);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmailIgnoreCase(String email);
    Optional<User> findByAuthProviderAndProviderId(String authProvider, String providerId);

    @Query(
            nativeQuery = true,
            name = "AdminUsersListing"
    )
    List<UserListing> listAllUsers();
}
