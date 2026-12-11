package com.example.billing.service;

import com.example.billing.dto.InvoiceItemRequestDto;
import com.example.billing.dto.InvoiceItemResponseDto;
import java.util.List;

public interface InvoiceItemService {

    InvoiceItemResponseDto addInvoiceItem(Long invoiceId, InvoiceItemRequestDto request);

    List<InvoiceItemResponseDto> getItemsByInvoiceId(Long invoiceId);

    InvoiceItemResponseDto getInvoiceItemById(Long itemId);

    InvoiceItemResponseDto updateInvoiceItem(Long itemId, InvoiceItemRequestDto request);

    void deleteInvoiceItem(Long itemId);
}
