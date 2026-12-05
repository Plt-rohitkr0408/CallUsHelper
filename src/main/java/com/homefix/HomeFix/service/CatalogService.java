package com.homefix.HomeFix.service;


import com.homefix.HomeFix.dto.request.CategoryDto;
import com.homefix.HomeFix.dto.request.ServiceItemDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;

import java.util.List;

public interface CatalogService {
    CategoryDto createCategory(CategoryDto categoryDto) throws BadRequestException;
    List<CategoryDto> getAllCategories();

    ServiceItemDto createServiceItem(ServiceItemDto serviceItemDto) throws ResourceNotFoundException;
    List<ServiceItemDto> getServiceItemsByCategory(Long categoryId) throws ResourceNotFoundException;
}