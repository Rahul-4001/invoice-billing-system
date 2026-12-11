package com.example.billing.mapper;

import com.example.billing.dto.CompanyRequestDto;
import com.example.billing.dto.CompanyResponseDto;
import com.example.billing.dto.CustomerRequestDto;
import com.example.billing.dto.CustomerResponseDto;
import com.example.billing.dto.InvoiceItemRequestDto;
import com.example.billing.dto.InvoiceItemResponseDto;
import com.example.billing.dto.InvoiceRequestDto;
import com.example.billing.dto.InvoiceResponseDto;
import com.example.billing.entity.Company;
import com.example.billing.entity.Customer;
import com.example.billing.entity.Invoice;
import com.example.billing.entity.InvoiceItem;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * Maps between JPA entities and API DTOs for core billing resources.
 */
@Component
public class BillingMapper {

    public Company toCompanyEntity(CompanyRequestDto request) {
        Company company = new Company();
        updateCompanyEntity(company, request);
        return company;
    }

    public void updateCompanyEntity(Company company, CompanyRequestDto request) {
        company.setCompanyName(request.getCompanyName());
        company.setGstin(request.getGstin());
        company.setEmail(request.getEmail());
        company.setAddress(request.getAddress());
    }

    public CompanyResponseDto toCompanyResponse(Company company) {
        CompanyResponseDto dto = new CompanyResponseDto();
        dto.setCompanyId(company.getCompanyId());
        dto.setCompanyName(company.getCompanyName());
        dto.setGstin(company.getGstin());
        dto.setEmail(company.getEmail());
        dto.setAddress(company.getAddress());
        return dto;
    }

    public Customer toCustomerEntity(CustomerRequestDto request, Company company) {
        Customer customer = new Customer();
        updateCustomerEntity(customer, request, company);
        return customer;
    }

    public void updateCustomerEntity(Customer customer, CustomerRequestDto request, Company company) {
        customer.setCustomerName(request.getCustomerName());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setBillingAddress(request.getBillingAddress());
        customer.setStatus(request.getStatus());
        customer.setCompany(company);
    }

    public CustomerResponseDto toCustomerResponse(Customer customer) {
        Company company = customer.getCompany();
        CustomerResponseDto dto = new CustomerResponseDto();
        dto.setCustomerId(customer.getCustomerId());
        dto.setCustomerName(customer.getCustomerName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setBillingAddress(customer.getBillingAddress());
        dto.setStatus(customer.getStatus());
        dto.setCompanyId(company != null ? company.getCompanyId() : null);
        dto.setCompanyName(company != null ? company.getCompanyName() : null);
        return dto;
    }

    public InvoiceItem toInvoiceItemEntity(InvoiceItemRequestDto request, Invoice invoice) {
        InvoiceItem item = new InvoiceItem();
        updateInvoiceItemEntity(item, request);
        item.setInvoice(invoice);
        return item;
    }

    public void updateInvoiceItemEntity(InvoiceItem item, InvoiceItemRequestDto request) {
        BigDecimal quantity = defaultZero(request.getQuantity());
        BigDecimal unitPrice = defaultZero(request.getUnitPrice());
        BigDecimal taxRate = defaultZero(request.getTaxRate());

        item.setDescription(request.getDescription());
        item.setQuantity(quantity);
        item.setUnitPrice(unitPrice);
        item.setTaxRate(taxRate);
        item.setAmount(quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP));
    }

    public InvoiceItemResponseDto toInvoiceItemResponse(InvoiceItem item) {
        InvoiceItemResponseDto dto = new InvoiceItemResponseDto();
        dto.setItemId(item.getItemId());
        dto.setInvoiceId(item.getInvoice() != null ? item.getInvoice().getInvoiceId() : null);
        dto.setDescription(item.getDescription());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTaxRate(item.getTaxRate());
        dto.setAmount(item.getAmount());
        return dto;
    }

    public void updateInvoiceFields(Invoice invoice, InvoiceRequestDto request, Customer customer) {
        invoice.setInvoiceNumber(request.getInvoiceNumber());
        invoice.setBillingPeriodStart(request.getBillingPeriodStart());
        invoice.setBillingPeriodEnd(request.getBillingPeriodEnd());
        invoice.setIssueDate(request.getIssueDate());
        invoice.setDueDate(request.getDueDate());
        invoice.setDiscount(defaultZero(request.getDiscount()).setScale(2, RoundingMode.HALF_UP));
        invoice.setStatus(request.getStatus());
        invoice.setCurrency(request.getCurrency());
        invoice.setCustomer(customer);
    }

    public InvoiceResponseDto toInvoiceResponse(Invoice invoice) {
        Customer customer = invoice.getCustomer();
        List<InvoiceItemResponseDto> itemResponses = invoice.getItems() == null
                ? Collections.<InvoiceItemResponseDto>emptyList()
                : invoice.getItems().stream()
                        .map(this::toInvoiceItemResponse)
                        .collect(Collectors.toList());

        InvoiceResponseDto dto = new InvoiceResponseDto();
        dto.setInvoiceId(invoice.getInvoiceId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setBillingPeriodStart(invoice.getBillingPeriodStart());
        dto.setBillingPeriodEnd(invoice.getBillingPeriodEnd());
        dto.setIssueDate(invoice.getIssueDate());
        dto.setDueDate(invoice.getDueDate());
        dto.setSubtotal(invoice.getSubtotal());
        dto.setDiscount(invoice.getDiscount());
        dto.setTaxAmount(invoice.getTaxAmount());
        dto.setTotalAmount(invoice.getTotalAmount());
        dto.setStatus(invoice.getStatus());
        dto.setCurrency(invoice.getCurrency());
        dto.setCustomerId(customer != null ? customer.getCustomerId() : null);
        dto.setCustomerName(customer != null ? customer.getCustomerName() : null);
        dto.setItems(itemResponses);
        return dto;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
