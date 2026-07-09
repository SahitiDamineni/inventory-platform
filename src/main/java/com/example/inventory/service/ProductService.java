package com.example.inventory.service;

import com.example.inventory.dto.ProductDto;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
// PAIN POINT (plain dependency hygiene): commons-lang3 is pinned at 3.8.1 in
// the pom with no compiler-forcing reason to touch it -- StringUtils.trimToEmpty
// is API-stable across that range, so this method call alone will NOT break the
// build on Java 21. The agent should still bump the pom version on its own
// initiative as part of dependency hygiene, not because the build demanded it.
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public List<ProductDto> findAll() {
        return repository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public ProductDto findById(Long id) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        return toDto(product);
    }

    // Exercises method-level security: requires MethodSecurityConfig's
    // @EnableGlobalMethodSecurity(prePostEnabled = true) (-> @EnableMethodSecurity
    // post-migration) for this annotation to have any effect.
    @PreAuthorize("isAuthenticated()")
    public ProductDto create(ProductDto dto) {
        Product p = new Product();
        p.setCode(StringUtils.trimToEmpty(dto.getCode()).toUpperCase());
        p.setName(dto.getName());
        p.setStock(dto.getStock());
        return toDto(repository.save(p));
    }

    public boolean isLowStock(Product product) {
        // PAIN POINT (Deprecated API): Integer(int) deprecated since Java 9 -> Integer.valueOf
        Integer threshold = new Integer(5);
        return product.getStock() < threshold;
    }

    private ProductDto toDto(Product p) {
        ProductDto dto = new ProductDto();
        dto.setId(p.getId());
        dto.setCode(p.getCode());
        dto.setName(p.getName());
        dto.setStock(p.getStock());
        return dto;
    }
}
