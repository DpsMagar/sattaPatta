package com.sattaPatta.Repositories;

import com.sattaPatta.Models.Donation;
import com.sattaPatta.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DonationRepository extends JpaRepository<Donation, Long> {

    List<Donation> findByUserOrderByCreatedAtDesc(User user);

    List<Donation> findAllByOrderByCreatedAtDesc();
}
