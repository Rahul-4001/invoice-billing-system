package com.example.billing.controller;

import com.example.billing.dto.InvoiceItemRequestDto;
import com.example.billing.dto.InvoiceItemResponseDto;
import com.example.billing.service.InvoiceItemService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InvoiceItemController {

    private final InvoiceItemService invoiceItemService;

   
    public InvoiceItemController(InvoiceItemService invoiceItemService) {
        this.invoiceItemService = invoiceItemService;
    }

    @PostMapping("/invoices/{invoiceId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public InvoiceItemResponseDto create(
            @PathVariable Long invoiceId,
            @Valid @RequestBody InvoiceItemRequestDto request) {
        return invoiceItemService.addInvoiceItem(invoiceId, request);
    }

    @GetMapping("/invoices/{invoiceId}/items")
    public List<InvoiceItemResponseDto> findByInvoice(@PathVariable Long invoiceId) {
        return invoiceItemService.getItemsByInvoiceId(invoiceId);
    }

    @GetMapping("/invoice-items/{itemId}")
    public InvoiceItemResponseDto findById(@PathVariable Long itemId) {
        return invoiceItemService.getInvoiceItemById(itemId);
    }

    @PutMapping("/invoice-items/{itemId}")
    public InvoiceItemResponseDto update(
            @PathVariable Long itemId,
            @Valid @RequestBody InvoiceItemRequestDto request) {
        return invoiceItemService.updateInvoiceItem(itemId, request);
    }

    @DeleteMapping("/invoice-items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long itemId) {
        invoiceItemService.deleteInvoiceItem(itemId);
    }
}
