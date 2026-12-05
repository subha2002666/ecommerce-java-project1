package com.ecommerce.controller;

import com.ecommerce.config.SessionAuth;
import com.ecommerce.dto.CompanyRequest;
import com.ecommerce.entity.Company;
import com.ecommerce.entity.CompanyMembership;
import com.ecommerce.service.CompanyService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {
    private final CompanyService companyService;
    private final SessionAuth sessionAuth;

    public CompanyController(CompanyService companyService, SessionAuth sessionAuth) {
        this.companyService = companyService;
        this.sessionAuth = sessionAuth;
    }

    @GetMapping("/me")
    public List<CompanyMembership> myCompanies(HttpSession session) {
        Long userId = sessionAuth.requireUserId(session);
        return companyService.membershipsForUser(userId);
    }

    @PostMapping
    public Company create(@Valid @RequestBody CompanyRequest request, HttpSession session) {
        sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        return companyService.createForOwner(request.getName(), sessionAuth.requireUserId(session));
    }

    @PostMapping("/{companyId}/employees")
    public CompanyMembership addEmployee(@PathVariable Long companyId,
                                         @RequestBody Map<String, String> body,
                                         HttpSession session) {
        sessionAuth.requireRole(session, "ADMIN", "HEAD_ADMIN");
        CompanyMembership membership = companyService.requireOwnerOrEmployee(sessionAuth.requireUserId(session));
        if (!membership.getCompany().getId().equals(companyId)
                || !"OWNER".equals(membership.getRole())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, "Only the company owner can add employees");
        }
        return companyService.addEmployee(companyId, body.get("email"));
    }
}
