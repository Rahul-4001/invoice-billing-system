package com.example.billing.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billing.dto.CompanyRequestDto;
import com.example.billing.dto.CompanyResponseDto;
import com.example.billing.entity.Company;
import com.example.billing.exception.ResourceNotFoundException;
import com.example.billing.mapper.BillingMapper;
import com.example.billing.repository.CompanyRepository;
import com.example.billing.service.CompanyService;

@Service
@Transactional
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final BillingMapper billingMapper;

    
    public CompanyServiceImpl(CompanyRepository companyRepository, BillingMapper billingMapper) {
        this.companyRepository = companyRepository;
        this.billingMapper = billingMapper;
    }

    @Override
    public CompanyResponseDto createCompany(CompanyRequestDto request) {
        Company company = billingMapper.toCompanyEntity(request);
        Company saved = companyRepository.save(company);
        return billingMapper.toCompanyResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponseDto> getAllCompanies() {
        return companyRepository.findAll().stream()
                .map(billingMapper::toCompanyResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponseDto getCompanyById(Long id) {
        Company company = findCompanyOrThrow(id);
        return billingMapper.toCompanyResponse(company);
    }

    @Override
    public CompanyResponseDto updateCompany(Long id, CompanyRequestDto request) {
        Company company = findCompanyOrThrow(id);
        billingMapper.updateCompanyEntity(company, request);
        Company saved = companyRepository.save(company);
        return billingMapper.toCompanyResponse(saved);
    }

    @Override
    public void deleteCompany(Long id) {
        Company company = findCompanyOrThrow(id);
        companyRepository.delete(company);
    }

    private Company findCompanyOrThrow(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company", id));
    }
}
