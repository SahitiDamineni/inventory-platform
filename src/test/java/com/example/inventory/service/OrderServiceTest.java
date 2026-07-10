package com.example.inventory.service;

import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import com.example.inventory.dto.OrderRequest;
import com.example.inventory.dto.OrderResponse;
import com.example.inventory.model.Order;
import com.example.inventory.model.Product;
import com.example.inventory.repository.OrderRepository;
import com.example.inventory.repository.ProductRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService service;

    @Test
    public void createOrderReducesStock() {
        Product product = new Product();
        product.setId(1L);
        product.setCode("SKU-100");
        product.setName("Laptop");
        product.setStock(10);

        when(productRepository.findByCode("SKU-100")).thenReturn(Optional.of(product));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderRequest request = new OrderRequest();
        request.setProductCode("SKU-100");
        request.setQuantity(3);

        OrderResponse response = service.createOrder(request);
        assertEquals("SKU-100", response.getProductCode());
        assertEquals(3, response.getQuantity());
    }

    @Test
    public void createOrderInsufficientStockThrows() {
        Product product = new Product();
        product.setCode("SKU-200");
        product.setStock(1);

        when(productRepository.findByCode("SKU-200")).thenReturn(Optional.of(product));

        OrderRequest request = new OrderRequest();
        request.setProductCode("SKU-200");
        request.setQuantity(5);

        assertThrows(IllegalArgumentException.class, () -> service.createOrder(request));
    }
}
