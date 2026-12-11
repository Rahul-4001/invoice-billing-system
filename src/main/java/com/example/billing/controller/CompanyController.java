package com.example.billing.controller;

import com.example.billing.dto.CompanyRequestDto;
import com.example.billing.dto.CompanyResponseDto;
import com.example.billing.service.CompanyService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/companies")
public class CompanyController {

    private final CompanyService companyService;

    @Autowired
    public CompanyController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CompanyResponseDto create(@Valid @RequestBody CompanyRequestDto request) {
        return companyService.createCompany(request);
    }

    @GetMapping
    public List<CompanyResponseDto> findAll() {
        return companyService.getAllCompanies();
    }

    @GetMapping("/{id}")
    public CompanyResponseDto findById(@PathVariable Long id) {
        return companyService.getCompanyById(id);
    }

    @PutMapping("/{id}")
    public CompanyResponseDto update(
            @PathVariable Long id,
            @Valid @RequestBody CompanyRequestDto request) {
        return companyService.updateCompany(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        companyService.deleteCompany(id);
    }
}
