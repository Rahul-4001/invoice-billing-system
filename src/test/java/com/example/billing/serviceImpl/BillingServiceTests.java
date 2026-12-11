package com.example.billing.serviceImpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.example.billing.exception.ResourceNotFoundException;
import com.example.billing.mapper.BillingMapper;
import com.example.billing.repository.CompanyRepository;
import com.example.billing.repository.CustomerRepository;
import com.example.billing.repository.InvoiceItemRepository;
import com.example.billing.repository.InvoiceRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BillingServiceTests {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private InvoiceRepository invoiceRepository;

    @Mock
    private InvoiceItemRepository invoiceItemRepository;

    private BillingMapper billingMapper;
    private InvoiceCalculator invoiceCalculator;
    private CompanyServiceImpl companyService;
    private CustomerServiceImpl customerService;
    private InvoiceServiceImpl invoiceService;
    private InvoiceItemServiceImpl invoiceItemService;

    @BeforeEach
    void setUp() {
        billingMapper = new BillingMapper();
        invoiceCalculator = new InvoiceCalculator();
        companyService = new CompanyServiceImpl(companyRepository, billingMapper);
        customerService = new CustomerServiceImpl(customerRepository, companyRepository, billingMapper);
        invoiceService = new InvoiceServiceImpl(
                invoiceRepository, customerRepository, billingMapper, invoiceCalculator);
        invoiceItemService = new InvoiceItemServiceImpl(
                invoiceItemRepository, invoiceRepository, billingMapper, invoiceCalculator);
    }

    @Test
    void createAndUpdateCompanySuccess() {
        CompanyRequestDto request = new CompanyRequestDto();
        request.setCompanyName("Acme Corp");
        request.setGstin("29ABCDE1234F1Z5");
        request.setEmail("billing@acme.com");
        request.setAddress("123 Main St");

        when(companyRepository.save(any(Company.class))).thenAnswer(invocation -> {
            Company saved = invocation.getArgument(0);
            if (saved.getCompanyId() == null) {
                saved.setCompanyId(1L);
            }
            return saved;
        });

        CompanyResponseDto created = companyService.createCompany(request);
        assertEquals(1L, created.getCompanyId());
        assertEquals("Acme Corp", created.getCompanyName());

        Company existing = new Company();
        existing.setCompanyId(1L);
        existing.setCompanyName("Acme Corp");
        when(companyRepository.findById(1L)).thenReturn(Optional.of(existing));

        CompanyRequestDto updateRequest = new CompanyRequestDto();
        updateRequest.setCompanyName("Acme Updated");
        updateRequest.setEmail("finance@acme.com");
        CompanyResponseDto updated = companyService.updateCompany(1L, updateRequest);
        assertEquals("Acme Updated", updated.getCompanyName());
        assertEquals("finance@acme.com", updated.getEmail());
    }

    @Test
    void createCustomerRequiresExistingCompany() {
        CustomerRequestDto request = new CustomerRequestDto();
        request.setCustomerName("John Doe");
        request.setEmail("john@example.com");
        request.setCompanyId(99L);
        when(companyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> customerService.createCustomer(request));
    }

    @Test
    void createCustomerMapsCompanyDetails() {
        Company company = new Company();
        company.setCompanyId(10L);
        company.setCompanyName("Beta LLC");
        when(companyRepository.findById(10L)).thenReturn(Optional.of(company));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer saved = invocation.getArgument(0);
            saved.setCustomerId(20L);
            return saved;
        });

        CustomerRequestDto request = new CustomerRequestDto();
        request.setCustomerName("Jane Smith");
        request.setEmail("jane@example.com");
        request.setPhone("555-0100");
        request.setBillingAddress("456 Oak Ave");
        request.setStatus("ACTIVE");
        request.setCompanyId(10L);

        CustomerResponseDto response = customerService.createCustomer(request);
        assertEquals(20L, response.getCustomerId());
        assertEquals(10L, response.getCompanyId());
        assertEquals("Beta LLC", response.getCompanyName());
    }

    @Test
    void createItemizedInvoiceCalculatesTotalsAndTaxes() {
        Customer customer = new Customer();
        customer.setCustomerId(5L);
        customer.setCustomerName("Jane Smith");
        when(customerRepository.findById(5L)).thenReturn(Optional.of(customer));
        when(invoiceRepository.save(any(Invoice.class))).thenAnswer(invocation -> {
            Invoice saved = invocation.getArgument(0);
            saved.setInvoiceId(100L);
            return saved;
        });

        InvoiceItemRequestDto item1 = new InvoiceItemRequestDto();
        item1.setDescription("Pro Plan");
        item1.setQuantity(new BigDecimal("2"));
        item1.setUnitPrice(new BigDecimal("50.00"));
        item1.setTaxRate(new BigDecimal("10"));

        InvoiceItemRequestDto item2 = new InvoiceItemRequestDto();
        item2.setDescription("Support Addon");
        item2.setQuantity(new BigDecimal("1"));
        item2.setUnitPrice(new BigDecimal("25.00"));
        item2.setTaxRate(new BigDecimal("20"));

        InvoiceRequestDto request = new InvoiceRequestDto();
        request.setInvoiceNumber("INV-001");
        request.setIssueDate(LocalDate.of(2026, 12, 1));
        request.setDueDate(LocalDate.of(2026, 12, 15));
        request.setDiscount(new BigDecimal("10.00"));
        request.setStatus("ISSUED");
        request.setCurrency("USD");
        request.setCustomerId(5L);
        request.setItems(Arrays.asList(item1, item2));

        InvoiceResponseDto response = invoiceService.createInvoice(request);
        assertEquals(100L, response.getInvoiceId());
        assertEquals(new BigDecimal("125.00"), response.getSubtotal());
        assertEquals(new BigDecimal("10.00"), response.getDiscount());
        assertEquals(new BigDecimal("15.00"), response.getTaxAmount());
        assertEquals(new BigDecimal("130.00"), response.getTotalAmount());
        assertNotNull(response.getItems());
        assertEquals(2, response.getItems().size());
    }

    @Test
    void createInvoiceRejectsDueDateBeforeIssueDate() {
        InvoiceRequestDto request = new InvoiceRequestDto();
        request.setInvoiceNumber("INV-002");
        request.setIssueDate(LocalDate.of(2026, 12, 10));
        request.setDueDate(LocalDate.of(2026, 12, 1));
        request.setCustomerId(5L);

        assertThrows(IllegalArgumentException.class, () -> invoiceService.createInvoice(request));
    }

    @Test
    void addInvoiceItemRecalculatesInvoiceTotals() {
        Invoice invoice = new Invoice();
        invoice.setInvoiceId(50L);
        invoice.setDiscount(BigDecimal.ZERO);

        when(invoiceRepository.findById(50L)).thenReturn(Optional.of(invoice));
        when(invoiceItemRepository.save(any(InvoiceItem.class))).thenAnswer(invocation -> {
            InvoiceItem item = invocation.getArgument(0);
            item.setItemId(77L);
            return item;
        });

        InvoiceItem savedForQuery = new InvoiceItem();
        savedForQuery.setItemId(77L);
        savedForQuery.setDescription("Consulting");
        savedForQuery.setQuantity(new BigDecimal("3"));
        savedForQuery.setUnitPrice(new BigDecimal("100.00"));
        savedForQuery.setTaxRate(new BigDecimal("18"));
        savedForQuery.setAmount(new BigDecimal("300.00"));
        savedForQuery.setInvoice(invoice);

        when(invoiceItemRepository.findByInvoiceInvoiceId(50L))
                .thenReturn(Collections.singletonList(savedForQuery));

        InvoiceItemRequestDto itemRequest = new InvoiceItemRequestDto();
        itemRequest.setDescription("Consulting");
        itemRequest.setQuantity(new BigDecimal("3"));
        itemRequest.setUnitPrice(new BigDecimal("100.00"));
        itemRequest.setTaxRate(new BigDecimal("18"));

        InvoiceItemResponseDto result = invoiceItemService.addInvoiceItem(50L, itemRequest);
        assertEquals(77L, result.getItemId());
        assertEquals(new BigDecimal("300.00"), result.getAmount());
        assertEquals(new BigDecimal("300.00"), invoice.getSubtotal());
        assertEquals(new BigDecimal("54.00"), invoice.getTaxAmount());
        assertEquals(new BigDecimal("354.00"), invoice.getTotalAmount());
        verify(invoiceRepository).save(invoice);
    }
}
