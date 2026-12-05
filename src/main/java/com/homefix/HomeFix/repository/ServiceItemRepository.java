package com.homefix.HomeFix.repository;

import com.homefix.HomeFix.model.ServiceItem;
import com.homefix.HomeFix.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceItemRepository extends JpaRepository<ServiceItem, Long> {
    List<ServiceItem> findByCategory(Category category);
    List<ServiceItem> findByCategoryId(Long categoryId);
}