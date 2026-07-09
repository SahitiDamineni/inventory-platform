package com.example.inventory.config;

import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(ProductRepository products) {
        return args -> {
            products.save(newProduct("SKU-100", "Laptop", 10));
            products.save(newProduct("SKU-200", "Desk Chair", 25));
            products.save(newProduct("SKU-300", "Coffee Mug", 100));
        };
    }

    private static Product newProduct(String code, String name, int stock) {
        Product p = new Product();
        p.setCode(code);
        p.setName(name);
        p.setStock(stock);
        return p;
    }
}
