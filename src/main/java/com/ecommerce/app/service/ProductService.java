package com.ecommerce.app.service;

import com.ecommerce.app.dto.ProductRequest;
import com.ecommerce.app.dto.ProductResponse;
import com.ecommerce.app.entity.Product;
import com.ecommerce.app.exception.ResourceNotFoundException;
import com.ecommerce.app.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public ProductResponse create(ProductRequest request) {
        Product product = modelMapper.map(request, Product.class);
        return modelMapper.map(productRepository.save(product), ProductResponse.class);
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findById(id);
        modelMapper.map(request, product);
        return modelMapper.map(productRepository.save(product), ProductResponse.class);
    }

    public void delete(Long id) {
        productRepository.delete(findById(id));
    }

    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream()
                .map(p -> modelMapper.map(p, ProductResponse.class))
                .toList();
    }

    public ProductResponse getById(Long id) {
        return modelMapper.map(findById(id), ProductResponse.class);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }
}
