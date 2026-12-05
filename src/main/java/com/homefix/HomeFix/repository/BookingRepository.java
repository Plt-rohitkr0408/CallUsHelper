package com.homefix.HomeFix.repository;

import com.homefix.HomeFix.model.Booking;
import com.homefix.HomeFix.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);
    List<Booking> findByUserId(Long userId);
    Optional<Booking> findByRazorpayOrderId(String id);
}