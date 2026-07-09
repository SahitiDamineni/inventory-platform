package com.example.inventory.repository;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.example.inventory.model.Order;
import com.example.inventory.model.Product;

import java.time.LocalDateTime;

import static org.junit.Assert.assertEquals;

@RunWith(SpringRunner.class)
@DataJpaTest
public class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private ProductRepository productRepository;

    @Test
    public void saveOrderWithProductRelation() {
        Product product = new Product();
        product.setCode("SKU-321");
        product.setName("Headphones");
        product.setStock(15);
        productRepository.save(product);

        Order order = new Order();
        order.setProduct(product);
        order.setQuantity(2);
        order.setCreatedAt(LocalDateTime.now());
        orderRepository.save(order);

        assertEquals(1, orderRepository.findAll().size());
        assertEquals("SKU-321", orderRepository.findAll().get(0).getProduct().getCode());
    }
}
