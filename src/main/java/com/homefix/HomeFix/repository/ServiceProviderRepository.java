package com.homefix.HomeFix.repository;

import com.homefix.HomeFix.model.ServiceProvider;
import com.homefix.HomeFix.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceProviderRepository extends JpaRepository<ServiceProvider, Long> {
    Optional<ServiceProvider> findByUser(User user);
    Optional<ServiceProvider> findByUserId(Long userId);
    List<ServiceProvider> findByPrimarySkillAndIsAvailableTrue(String primarySkill);
    @Query(
            """
                    SELECT DISTINCT p FROM ServiceProvider p
                    JOIN p.user u 
                    JOIN Address a ON a.user=  u
                    WHERE p.primarySkill = :skill 
                    AND a.city = :city 
                    AND p.isAvailable = true
                    AND p.isVerified = true 
                    ORDER BY p.rating DESC , p.experienceYears DESC
                    """
    )
    List<ServiceProvider> findOptimalProviders(@Param("skill") String skill,@Param("city") String city);
}
