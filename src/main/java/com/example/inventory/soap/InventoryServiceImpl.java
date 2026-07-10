package com.example.inventory.soap;

import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;
import org.springframework.stereotype.Component;

// PAIN POINT: same javax.jws -> jakarta.jws namespace change as the interface,
// driven by the CXF starter version in pom.xml.
import jakarta.jws.WebService;

@Component
@WebService(serviceName = "InventoryService", endpointInterface = "com.example.inventory.soap.InventoryService")
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;

    public InventoryServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public int checkStock(String productCode) {
        Product product = productRepository.findByCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));
        return product.getStock();
    }

    @Override
    public boolean reserveStock(String productCode, int quantity) {
        Product product = productRepository.findByCode(productCode)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productCode));
        if (product.getStock() < quantity) {
            return false;
        }
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);
        return true;
    }
}
