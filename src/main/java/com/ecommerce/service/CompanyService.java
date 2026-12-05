package com.ecommerce.service;

import com.ecommerce.entity.Company;
import com.ecommerce.entity.CompanyMembership;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.User;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.CompanyMembershipRepository;
import com.ecommerce.repository.CompanyRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CompanyService {
    private final CompanyRepository companyRepository;
    private final CompanyMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CompanyService(CompanyRepository companyRepository,
                          CompanyMembershipRepository membershipRepository,
                          UserRepository userRepository,
                          ProductRepository productRepository) {
        this.companyRepository = companyRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Company createForOwner(String name, Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Owner account not found"));
        if (!"ADMIN".equals(owner.getRole()) && !"HEAD_ADMIN".equals(owner.getRole())) {
            throw new IllegalArgumentException("The company owner must be an administrator account");
        }

        if (membershipRepository.findFirstByUserId(ownerId).isPresent()) {
            throw new IllegalArgumentException("This account already belongs to a company");
        }

        String baseSlug = slugify(name);
        String slug = baseSlug;
        int suffix = 2;
        while (companyRepository.findBySlug(slug).isPresent()) {
            slug = baseSlug + "-" + suffix++;
        }

        Company company = companyRepository.save(new Company(name.trim(), slug));
        membershipRepository.save(new CompanyMembership(company, owner, "OWNER"));

        for (Product product : productRepository.findBySellerId(ownerId)) {
            product.setCompany(company);
            productRepository.save(product);
        }
        return company;
    }

    @Transactional
    public CompanyMembership addEmployee(Long companyId, String email) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        User employee = userRepository.findByEmail(email.trim())
                .orElseThrow(() -> new IllegalArgumentException("No account found with that email"));
        if (!"ADMIN".equals(employee.getRole())) {
            throw new IllegalArgumentException("The employee must be an administrator account");
        }
        return membershipRepository.findByCompanyIdAndUserId(companyId, employee.getId())
                .orElseGet(() -> membershipRepository.save(new CompanyMembership(company, employee, "EMPLOYEE")));
    }

    public List<CompanyMembership> membershipsForUser(Long userId) {
        return membershipRepository.findByUserId(userId);
    }

    public CompanyMembership requireOwnerOrEmployee(Long userId) {
        return membershipRepository.findFirstByUserId(userId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.FORBIDDEN, "No company membership found"));
    }

    private String slugify(String value) {
        String normalized = Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
        return normalized.isBlank() ? "company" : normalized;
    }
}
