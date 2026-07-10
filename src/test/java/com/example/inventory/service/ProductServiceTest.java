package com.example.inventory.service;

// JUnit 4 + Mockito -> migrate to JUnit 5 + MockitoExtension.
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.inventory.dto.ProductDto;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product sample;

    @BeforeEach
    public void setUp() {
        sample = new Product();
        sample.setId(1L);
        sample.setCode("SKU-100");
        sample.setName("Laptop");
        sample.setStock(10);
    }

    @Test
    public void findByIdReturnsProduct() {
        when(repository.findById(1L)).thenReturn(Optional.of(sample));
        ProductDto dto = service.findById(1L);
        assertEquals("Laptop", dto.getName());
    }

    @Test
    public void findByIdMissingThrows() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    public void findAllReturnsList() {
        when(repository.findAll()).thenReturn(Arrays.asList(sample));
        assertEquals(1, service.findAll().size());
    }

    @Test
    public void createTrimsAndUppercasesCode() {
        when(repository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        ProductDto in = new ProductDto();
        in.setCode("  sku-400  ");
        in.setName("Mug");
        in.setStock(5);

        ProductDto out = service.create(in);
        assertEquals("SKU-400", out.getCode());
    }

    @Test
    public void isLowStockTrueBelowThreshold() {
        Product p = new Product();
        p.setStock(2);
        assertTrue(service.isLowStock(p));
    }

    @Test
    public void isLowStockFalseAtOrAboveThreshold() {
        Product p = new Product();
        p.setStock(10);
        assertFalse(service.isLowStock(p));
    }
}
