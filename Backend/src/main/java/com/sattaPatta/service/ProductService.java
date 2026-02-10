package com.sattaPatta.service;

import com.sattaPatta.dto.ProductRequest;
import com.sattaPatta.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse create(ProductRequest request);

    List<ProductResponse> findAll();
}
