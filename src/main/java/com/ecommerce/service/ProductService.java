package com.ecommerce.service;

import com.ecommerce.dto.ProductRequest;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public List<Product> getAll(String search, String category) {
        if (search != null && !search.isBlank()) return productRepository.findByNameContainingIgnoreCase(search);
        if (category != null && !category.isBlank()) return productRepository.findByCategoryIgnoreCase(category);
        return productRepository.findAll();
    }

    public List<Product> getManageableProducts(Long userId, String role) {
        return "HEAD_ADMIN".equals(role) ? productRepository.findAll() : productRepository.findBySellerId(userId);
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public Product create(ProductRequest request, Long userId, String role) {
        Product product = toEntity(request);
        if ("ADMIN".equals(role)) {
            User seller = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Seller account not found"));
            product.setSeller(seller);
        }
        return productRepository.save(product);
    }

    public Product update(Long id, ProductRequest request, Long userId, String role) {
        Product product = getById(id);
        ensureCanManage(product, userId, role);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
        return productRepository.save(product);
    }

    public void delete(Long id, Long userId, String role) {
        Product product = getById(id);
        ensureCanManage(product, userId, role);
        productRepository.delete(product);
    }

    private void ensureCanManage(Product product, Long userId, String role) {
        if ("HEAD_ADMIN".equals(role)) return;
        if (!"ADMIN".equals(role) || product.getSeller() == null
                || !product.getSeller().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only manage your own products");
        }
    }

    private Product toEntity(ProductRequest request) {
        return new Product(request.getName(), request.getDescription(), request.getPrice(),
                request.getStock(), request.getCategory(), request.getImageUrl());
    }
}
