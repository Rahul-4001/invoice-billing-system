package com.example.billing.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billing.dto.CustomerRequestDto;
import com.example.billing.dto.CustomerResponseDto;
import com.example.billing.entity.Company;
import com.example.billing.entity.Customer;
import com.example.billing.exception.ResourceNotFoundException;
import com.example.billing.mapper.BillingMapper;
import com.example.billing.repository.CompanyRepository;
import com.example.billing.repository.CustomerRepository;
import com.example.billing.service.CustomerService;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CompanyRepository companyRepository;
    private final BillingMapper billingMapper;

    public CustomerServiceImpl(
            CustomerRepository customerRepository,
            CompanyRepository companyRepository,
            BillingMapper billingMapper) {
        this.customerRepository = customerRepository;
        this.companyRepository = companyRepository;
        this.billingMapper = billingMapper;
    }

    @Override
    public CustomerResponseDto createCustomer(CustomerRequestDto request) {
        Company company = findCompanyOrThrow(request.getCompanyId());
        Customer customer = billingMapper.toCustomerEntity(request, company);
        Customer saved = customerRepository.save(customer);
        return billingMapper.toCustomerResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponseDto> getAllCustomers(Long companyId) {
        List<Customer> customers;
        if (companyId != null) {
            findCompanyOrThrow(companyId);
            customers = customerRepository.findByCompanyCompanyId(companyId);
        } else {
            customers = customerRepository.findAll();
        }
        return customers.stream()
                .map(billingMapper::toCustomerResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDto getCustomerById(Long id) {
        Customer customer = findCustomerOrThrow(id);
        return billingMapper.toCustomerResponse(customer);
    }

    @Override
    public CustomerResponseDto updateCustomer(Long id, CustomerRequestDto request) {
        Customer customer = findCustomerOrThrow(id);
        Company company = findCompanyOrThrow(request.getCompanyId());
        billingMapper.updateCustomerEntity(customer, request, company);
        Customer saved = customerRepository.save(customer);
        return billingMapper.toCustomerResponse(saved);
    }

    @Override
    public void deleteCustomer(Long id) {
        Customer customer = findCustomerOrThrow(id);
        customerRepository.delete(customer);
    }

    private Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private Company findCompanyOrThrow(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new ResourceNotFoundException("Company", companyId));
    }

	@Override
	public List<CustomerResponseDto> getCustomerByCompanyId(Long companyId) {
		return customerRepository.findByCompanyCompanyId(companyId).stream()
		        .map(billingMapper::toCustomerResponse)
		        .collect(Collectors.toList());
	}
}
