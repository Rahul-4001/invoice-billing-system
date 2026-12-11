package com.example.billing.service;

import com.example.billing.dto.InvoiceRequestDto;
import com.example.billing.dto.InvoiceResponseDto;
import java.util.List;

public interface InvoiceService {

    InvoiceResponseDto createInvoice(InvoiceRequestDto request);

    List<InvoiceResponseDto> getAllInvoices(Long customerId);

    InvoiceResponseDto getInvoiceById(Long id);

    InvoiceResponseDto updateInvoice(Long id, InvoiceRequestDto request);

    void deleteInvoice(Long id);
}
