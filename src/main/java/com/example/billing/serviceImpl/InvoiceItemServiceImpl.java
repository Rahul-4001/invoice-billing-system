package com.example.billing.serviceImpl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.billing.dto.InvoiceItemRequestDto;
import com.example.billing.dto.InvoiceItemResponseDto;
import com.example.billing.entity.Invoice;
import com.example.billing.entity.InvoiceItem;
import com.example.billing.exception.ResourceNotFoundException;
import com.example.billing.mapper.BillingMapper;
import com.example.billing.repository.InvoiceItemRepository;
import com.example.billing.repository.InvoiceRepository;
import com.example.billing.service.InvoiceItemService;

@Service
@Transactional
public class InvoiceItemServiceImpl implements InvoiceItemService {

    private final InvoiceItemRepository invoiceItemRepository;
    private final InvoiceRepository invoiceRepository;
    private final BillingMapper billingMapper;
    private final InvoiceCalculator invoiceCalculator;

    @Autowired
    public InvoiceItemServiceImpl(
            InvoiceItemRepository invoiceItemRepository,
            InvoiceRepository invoiceRepository,
            BillingMapper billingMapper,
            InvoiceCalculator invoiceCalculator) {
        this.invoiceItemRepository = invoiceItemRepository;
        this.invoiceRepository = invoiceRepository;
        this.billingMapper = billingMapper;
        this.invoiceCalculator = invoiceCalculator;
    }

    @Override
    public InvoiceItemResponseDto addInvoiceItem(Long invoiceId, InvoiceItemRequestDto request) {
        Invoice invoice = findInvoiceOrThrow(invoiceId);
        InvoiceItem item = billingMapper.toInvoiceItemEntity(request, invoice);
        InvoiceItem saved = invoiceItemRepository.save(item);

        if (invoice.getItems() != null && !invoice.getItems().contains(saved)) {
            invoice.getItems().add(saved);
        }
        recalculateAndSaveInvoice(invoice);
        return billingMapper.toInvoiceItemResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceItemResponseDto> getItemsByInvoiceId(Long invoiceId) {
        findInvoiceOrThrow(invoiceId);
        return invoiceItemRepository.findByInvoiceInvoiceId(invoiceId).stream()
                .map(billingMapper::toInvoiceItemResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public InvoiceItemResponseDto getInvoiceItemById(Long itemId) {
        InvoiceItem item = findItemOrThrow(itemId);
        return billingMapper.toInvoiceItemResponse(item);
    }

    @Override
    public InvoiceItemResponseDto updateInvoiceItem(Long itemId, InvoiceItemRequestDto request) {
        InvoiceItem item = findItemOrThrow(itemId);
        billingMapper.updateInvoiceItemEntity(item, request);
        InvoiceItem saved = invoiceItemRepository.save(item);
        recalculateAndSaveInvoice(saved.getInvoice());
        return billingMapper.toInvoiceItemResponse(saved);
    }

    @Override
    public void deleteInvoiceItem(Long itemId) {
        InvoiceItem item = findItemOrThrow(itemId);
        Invoice invoice = item.getInvoice();
        if (invoice.getItems() != null) {
            invoice.getItems().remove(item);
        }
        invoiceItemRepository.delete(item);
        invoiceItemRepository.flush();
        recalculateAndSaveInvoice(invoice);
    }

    private void recalculateAndSaveInvoice(Invoice invoice) {
        List<InvoiceItem> items = invoiceItemRepository.findByInvoiceInvoiceId(invoice.getInvoiceId());
        invoiceCalculator.recalculateFromItems(invoice, items);
        invoiceRepository.save(invoice);
    }

    private Invoice findInvoiceOrThrow(Long invoiceId) {
        return invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new ResourceNotFoundException("Invoice", invoiceId));
    }

    private InvoiceItem findItemOrThrow(Long itemId) {
        return invoiceItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("InvoiceItem", itemId));
    }
}
