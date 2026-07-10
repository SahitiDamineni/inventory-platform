package com.example.inventory.repository;

// JUnit 4 JPA-slice test. Migration to JUnit 5: drop .
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;


import com.example.inventory.model.Product;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


@DataJpaTest
public class ProductRepositoryTest {

    @Autowired
    private ProductRepository repository;

    @Test
    public void saveAndFindByCode() {
        Product p = new Product();
        p.setCode("SKU-999");
        p.setName("Test Widget");
        p.setStock(7);
        repository.save(p);

        Optional<Product> found = repository.findByCode("SKU-999");
        assertTrue(found.isPresent());
        assertEquals("Test Widget", found.get().getName());
    }
}
