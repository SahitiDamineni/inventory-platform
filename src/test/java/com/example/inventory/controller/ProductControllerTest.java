package com.example.inventory.controller;

// JUnit 4 web-slice test. Migration to JUnit 5: drop @RunWith(SpringRunner.class)
// (the @WebMvcTest meta-annotation brings SpringExtension under JUnit 5).
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import com.example.inventory.dto.ProductDto;
import com.example.inventory.exception.ResourceNotFoundException;
import com.example.inventory.service.ProductService;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService service;

    private ProductDto dto() {
        ProductDto d = new ProductDto();
        d.setId(1L);
        d.setCode("SKU-100");
        d.setName("Laptop");
        d.setStock(10);
        return d;
    }

    @Test
    public void getAllReturnsOk() throws Exception {
        when(service.findAll()).thenReturn(Collections.singletonList(dto()));
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value("SKU-100"));
    }

    @Test
    public void getByIdNotFoundReturns404() throws Exception {
        when(service.findById(99L)).thenThrow(new ResourceNotFoundException("Product not found: 99"));
        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void createReturns201() throws Exception {
        when(service.create(any(ProductDto.class))).thenReturn(dto());
        String json = "{\"code\":\"SKU-100\",\"name\":\"Laptop\",\"stock\":10}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Laptop"));
    }

    @Test
    public void createInvalidReturns400() throws Exception {
        String json = "{\"stock\":-1}";
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
