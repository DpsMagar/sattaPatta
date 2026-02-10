package com.sattaPatta.service.impl;

import com.sattaPatta.dto.ProductRequest;
import com.sattaPatta.dto.ProductResponse;
import com.sattaPatta.entity.Product;
import com.sattaPatta.repository.ProductRepository;
import com.sattaPatta.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        product.setName(request.name());
        product.setCategory(request.category());
        product.setConditionLabel(request.condition());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setStatus(request.stock() != null && request.stock() > 0 ? "LIVE" : "DRAFT");
        product.setDescription(request.description());
        product.setImageUrl(request.imageUrl());

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return productRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getConditionLabel(),
                product.getPrice(),
                product.getStock(),
                product.getStatus(),
                product.getDescription(),
                product.getImageUrl(),
                product.getCreatedAt()
        );
    }
}
