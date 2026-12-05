package com.homefix.HomeFix.service.Impl;

import com.homefix.HomeFix.dto.request.CategoryDto;
import com.homefix.HomeFix.dto.request.ServiceItemDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.model.Category;
import com.homefix.HomeFix.model.ServiceItem;
import com.homefix.HomeFix.repository.CategoryRepository;
import com.homefix.HomeFix.repository.ServiceItemRepository;
import com.homefix.HomeFix.service.CatalogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final CategoryRepository categoryRepository;
    private final ServiceItemRepository serviceItemRepository;

    @Override
    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) throws BadRequestException {
        if (categoryRepository.existsByName(categoryDto.getName())) {
            throw new BadRequestException("Category already exists with name: " + categoryDto.getName());
        }

        Category category = Category.builder()
                .name(categoryDto.getName())
                .description(categoryDto.getDescription())
                .imageUrl(categoryDto.getImageUrl())
                .build();

        Category savedCategory = categoryRepository.save(category);
        return mapToCategoryDto(savedCategory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::mapToCategoryDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ServiceItemDto createServiceItem(ServiceItemDto serviceItemDto) throws ResourceNotFoundException {
        Category category = categoryRepository.findById(serviceItemDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + serviceItemDto.getCategoryId()));

        ServiceItem serviceItem = ServiceItem.builder()
                .name(serviceItemDto.getName())
                .description(serviceItemDto.getDescription())
                .price(serviceItemDto.getPrice())
                .estimatedDurationMinutes(serviceItemDto.getEstimatedDurationMinutes())
                .imageUrl(serviceItemDto.getImageUrl())
                .category(category)
                .build();

        ServiceItem savedItem = serviceItemRepository.save(serviceItem);
        return mapToServiceItemDto(savedItem);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceItemDto> getServiceItemsByCategory(Long categoryId) throws ResourceNotFoundException {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }

        return serviceItemRepository.findByCategoryId(categoryId).stream()
                .map(this::mapToServiceItemDto)
                .collect(Collectors.toList());
    }

    private CategoryDto mapToCategoryDto(Category category) {
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .build();
    }

    private ServiceItemDto mapToServiceItemDto(ServiceItem item) {
        return ServiceItemDto.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .price(item.getPrice())
                .estimatedDurationMinutes(item.getEstimatedDurationMinutes())
                .imageUrl(item.getImageUrl())
                .categoryId(item.getCategory().getId())
                .build();
    }
}