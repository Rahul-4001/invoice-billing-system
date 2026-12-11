package com.example.billing.service;

import com.example.billing.dto.CompanyRequestDto;
import com.example.billing.dto.CompanyResponseDto;
import java.util.List;

public interface CompanyService {

    CompanyResponseDto createCompany(CompanyRequestDto request);

    List<CompanyResponseDto> getAllCompanies();

    CompanyResponseDto getCompanyById(Long id);

    CompanyResponseDto updateCompany(Long id, CompanyRequestDto request);

    void deleteCompany(Long id);
}
