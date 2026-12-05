package com.ecommerce.repository;

import com.ecommerce.entity.CompanyMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyMembershipRepository extends JpaRepository<CompanyMembership, Long> {
    Optional<CompanyMembership> findByCompanyIdAndUserId(Long companyId, Long userId);
    Optional<CompanyMembership> findFirstByUserId(Long userId);
    List<CompanyMembership> findByCompanyId(Long companyId);
    List<CompanyMembership> findByUserId(Long userId);
}
