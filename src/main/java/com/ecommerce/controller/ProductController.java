package com.ecommerce.controller;

import com.ecommerce.config.SessionAuth;
import com.ecommerce.dto.ProductRequest;
import com.ecommerce.entity.Product;
import com.ecommerce.service.ProductService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;
    private final SessionAuth sessionAuth;

    public ProductController(ProductService productService, SessionAuth sessionAuth) {
        this.productService = productService;
        this.sessionAuth = sessionAuth;
    }

    @GetMapping
    public List<Product> getAll(@RequestParam(required = false) String search,
                                @RequestParam(required = false) String category) {
        return productService.getAll(search, category);
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) { return productService.getById(id); }

    @GetMapping("/manage")
    public List<Product> manageableProducts(HttpSession session) {
        String role = sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        Long userId = sessionAuth.requireUserId(session);
        return productService.getManageableProducts(userId, role);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest request, HttpSession session) {
        String role = sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        return productService.create(request, sessionAuth.requireUserId(session), role);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest request, HttpSession session) {
        String role = sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        return productService.update(id, request, sessionAuth.requireUserId(session), role);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpSession session) {
        String role = sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        productService.delete(id, sessionAuth.requireUserId(session), role);
    }
}
