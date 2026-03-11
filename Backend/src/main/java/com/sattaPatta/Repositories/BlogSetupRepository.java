package com.sattaPatta.Repositories;

import com.sattaPatta.Models.BlogSetup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlogSetupRepository extends JpaRepository<BlogSetup, Long> {
    Optional<BlogSetup> findTopByOrderByIdAsc();
}
