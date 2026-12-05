package com.ecommerce.repository;

import com.ecommerce.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findBySlug(String slug);
    Optional<Company> findByNameIgnoreCase(String name);
}
