package com.example.billing.service;

import com.example.billing.dto.CustomerRequestDto;
import com.example.billing.dto.CustomerResponseDto;
import java.util.List;

public interface CustomerService {

    CustomerResponseDto createCustomer(CustomerRequestDto request);

    List<CustomerResponseDto> getAllCustomers(Long companyId);

    CustomerResponseDto getCustomerById(Long id);

    CustomerResponseDto updateCustomer(Long id, CustomerRequestDto request);

    void deleteCustomer(Long id);
    
    List<CustomerResponseDto> getCustomerByCompanyId(Long companyId);
}
