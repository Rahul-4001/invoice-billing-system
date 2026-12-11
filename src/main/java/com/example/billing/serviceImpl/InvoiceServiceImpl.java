package com.example.billing.serviceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billing.dto.InvoiceItemRequestDto;
import com.example.billing.dto.InvoiceRequestDto;
import com.example.billing.dto.InvoiceResponseDto;
import com.example.billing.entity.Customer;
import com.example.billing.entity.Invoice;
import com.example.billing.entity.InvoiceItem;
import com.example.billing.exception.ResourceNotFoundException;
import com.example.billing.mapper.BillingMapper;
import com.example.billing.repository.CustomerRepository;
import com.example.billing.repository.InvoiceRepository;
import com.example.billing.service.InvoiceService;

@Service
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final CustomerRepository customerRepository;
    private final BillingMapper billingMapper;
    private final InvoiceCalculator invoiceCalculator;

    @Autowired
    public InvoiceServiceImpl(
            InvoiceRepository invoiceRepository,
            CustomerRepository customerRepository,
            BillingMapper billingMapper,
            InvoiceCalculator invoiceCalculator) {
        this.invoiceRepository = invoiceRepository;
        this.customerRepository = customerRepository;
        this.billingMapper = billingMapper;
        this.invoiceCalculator = invoiceCalculator;
    }

    @Override
    public InvoiceResponseDto createInvoice(InvoiceRequestDto request) {
        invoiceCalculator.validateDates(request);
        Customer customer = findCustomerOrThrow(request.getCustomerId());

        Invoice invoice = new Invoice();
        invoice.setItems(new ArrayList<InvoiceItem>());
        billingMapper.updateInvoiceFields(invoice, request, customer);

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            addItemsToInvoice(invoice, request.getItems());
            invoiceCalculator.recalculateFromItems(invoice, invoice.getItems());
        } else {
            invoiceCalculator.applySummaryAmounts(invoice, request);
        }

        Invoice saved = invoiceRepository.save(invoice);
        return billingMapper.toInvoiceResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceResponseDto> getAllInvoices(Long customerId) {
        List<Invoice> invoices;
        if (customerId != null) {
            findCustomerOrThrow(customerId);
            invoices = invoiceRepository.findByCustomerCustomerId(customerId);
        } else {
            invoices = invoiceRepository.findAll();
        }
        return invoices.stream()
                .map(billingMapper::toInvoiceResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceResponseDto getInvoiceById(Long id) {
        Invoice invoice = findInvoiceOrThrow(id);
        return billingMapper.toInvoiceResponse(invoice);
    }

    @Override
    public InvoiceResponseDto updateInvoice(Long id, InvoiceRequestDto request) {
        invoiceCalculator.validateDates(request);
        Invoice invoice = findInvoiceOrThrow(id);
        Customer customer = findCustomerOrThrow(request.getCustomerId());

        billingMapper.updateInvoiceFields(invoice, request, customer);

        if (request.getItems() != null) {
            if (invoice.getItems() == null) {
                invoice.setItems(new ArrayList<InvoiceItem>());
            } else {
                invoice.getItems().clear();
            }
            addItemsToInvoice(invoice, request.getItems());
            if (!invoice.getItems().isEmpty()) {
                invoiceCalculator.recalculateFromItems(invoice, invoice.getItems());
            } else {
                invoiceCalculator.applySummaryAmounts(invoice, request);
            }
        } else if (invoice.getItems() != null && !invoice.getItems().isEmpty()) {
            invoiceCalculator.recalculateFromItems(invoice, invoice.getItems());
        } else {
            invoiceCalculator.applySummaryAmounts(invoice, request);
        }

        Invoice saved = invoiceRepository.save(invoice);
        return billingMapper.toInvoiceResponse(saved);
    }

    @Override
    public void deleteInvoice(Long id) {
        Invoice invoice = findInvoiceOrThrow(id);
        invoiceRepository.delete(invoice);
    }

    private void addItemsToInvoice(Invoice invoice, List<InvoiceItemRequestDto> itemRequests) {
        for (InvoiceItemRequestDto itemRequest : itemRequests) {
            InvoiceItem item = billingMapper.toInvoiceItemEntity(itemRequest, invoice);
            invoice.getItems().add(item);
        }
    }

    private Invoice findInvoiceOrThrow(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", id));
    }

    private Customer findCustomerOrThrow(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }
}
