package com.homefix.HomeFix.contorller;

import com.homefix.HomeFix.dto.request.CategoryDto;
import com.homefix.HomeFix.dto.request.ServiceItemDto;
import com.homefix.HomeFix.exception.BadRequestException;
import com.homefix.HomeFix.exception.ResourceNotFoundException;
import com.homefix.HomeFix.service.CatalogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @PostMapping("/categories")
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryDto categoryDto) throws BadRequestException {
        CategoryDto created = catalogService.createCategory(categoryDto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        return ResponseEntity.ok(catalogService.getAllCategories());
    }

    @PostMapping("/services")
    public ResponseEntity<ServiceItemDto> createServiceItem(@Valid @RequestBody ServiceItemDto serviceItemDto) throws ResourceNotFoundException {
        ServiceItemDto created = catalogService.createServiceItem(serviceItemDto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/categories/{categoryId}/services")
    public ResponseEntity<List<ServiceItemDto>> getServicesByCategory(@PathVariable Long categoryId) throws ResourceNotFoundException {
        return ResponseEntity.ok(catalogService.getServiceItemsByCategory(categoryId));
    }
}