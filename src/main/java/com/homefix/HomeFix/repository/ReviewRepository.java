package com.homefix.HomeFix.repository;

import com.homefix.HomeFix.model.Review;
import com.homefix.HomeFix.model.ServiceProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByServiceProvider(ServiceProvider provider);
    Optional<Review> findByBookingId(Long bookingId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.serviceProvider.id = :providerId")
    Double calculateAverageRatingByProviderId(@Param("providerId") Long providerId);
}