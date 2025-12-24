package com.web.product_service.service;

import com.web.product_service.dto.ProductRequest;
import com.web.product_service.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    void createProduct(ProductRequest productRequest);

    List<ProductResponse> getAllProducts();
}
