package com.example.billing.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.billing.dto.CompanyRequestDto;
import com.example.billing.dto.CompanyResponseDto;
import com.example.billing.dto.CustomerRequestDto;
import com.example.billing.dto.CustomerResponseDto;
import com.example.billing.dto.InvoiceItemRequestDto;
import com.example.billing.dto.InvoiceItemResponseDto;
import com.example.billing.dto.InvoiceRequestDto;
import com.example.billing.dto.InvoiceResponseDto;
import com.example.billing.exception.GlobalExceptionHandler;
import com.example.billing.exception.ResourceNotFoundException;
import com.example.billing.service.CompanyService;
import com.example.billing.service.CustomerService;
import com.example.billing.service.InvoiceItemService;
import com.example.billing.service.InvoiceService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = {
        CompanyController.class,
        CustomerController.class,
        InvoiceController.class,
        InvoiceItemController.class
})
@Import(GlobalExceptionHandler.class)
class BillingControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CompanyService companyService;

    @MockBean
    private CustomerService customerService;

    @MockBean
    private InvoiceService invoiceService;

    @MockBean
    private InvoiceItemService invoiceItemService;

    @Test
    void createCompanyReturnsCreatedDto() throws Exception {
        CompanyRequestDto request = new CompanyRequestDto();
        request.setCompanyName("Acme Corp");
        request.setEmail("billing@acme.com");

        CompanyResponseDto response = new CompanyResponseDto();
        response.setCompanyId(1L);
        response.setCompanyName("Acme Corp");
        response.setEmail("billing@acme.com");

        when(companyService.createCompany(any(CompanyRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.companyId").value(1L))
                .andExpect(jsonPath("$.companyName").value("Acme Corp"));
    }

    @Test
    void createCompanyValidationFailureReturnsFieldErrors() throws Exception {
        CompanyRequestDto invalidRequest = new CompanyRequestDto();
        invalidRequest.setCompanyName(" ");
        invalidRequest.setEmail("not-an-email");

        mockMvc.perform(post("/api/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.companyName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void getCustomerNotFoundReturns404() throws Exception {
        when(customerService.getCustomerById(404L))
                .thenThrow(new ResourceNotFoundException("Customer", 404L));

        mockMvc.perform(get("/api/customers/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Customer not found with id: 404"));
    }

    @Test
    void updateCustomerAndDeleteWork() throws Exception {
        CustomerRequestDto request = new CustomerRequestDto();
        request.setCustomerName("Updated Customer");
        request.setEmail("updated@example.com");
        request.setCompanyId(1L);

        CustomerResponseDto response = new CustomerResponseDto();
        response.setCustomerId(2L);
        response.setCustomerName("Updated Customer");
        response.setEmail("updated@example.com");
        response.setCompanyId(1L);
        response.setCompanyName("Acme Corp");

        when(customerService.updateCustomer(eq(2L), any(CustomerRequestDto.class))).thenReturn(response);
        doNothing().when(customerService).deleteCustomer(2L);

        mockMvc.perform(put("/api/customers/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Updated Customer"));

        mockMvc.perform(delete("/api/customers/2"))
                .andExpect(status().isNoContent());
    }

    @Test
    void createInvoiceAndAddItemWork() throws Exception {
        InvoiceRequestDto invoiceRequest = new InvoiceRequestDto();
        invoiceRequest.setInvoiceNumber("INV-100");
        invoiceRequest.setCustomerId(2L);
        invoiceRequest.setCurrency("USD");

        InvoiceResponseDto invoiceResponse = new InvoiceResponseDto();
        invoiceResponse.setInvoiceId(10L);
        invoiceResponse.setInvoiceNumber("INV-100");
        invoiceResponse.setCustomerId(2L);
        invoiceResponse.setTotalAmount(new BigDecimal("0.00"));
        invoiceResponse.setItems(Collections.<InvoiceItemResponseDto>emptyList());

        when(invoiceService.createInvoice(any(InvoiceRequestDto.class))).thenReturn(invoiceResponse);

        mockMvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invoiceRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceId").value(10L))
                .andExpect(jsonPath("$.invoiceNumber").value("INV-100"));

        InvoiceItemRequestDto itemRequest = new InvoiceItemRequestDto();
        itemRequest.setDescription("Setup Fee");
        itemRequest.setQuantity(new BigDecimal("1"));
        itemRequest.setUnitPrice(new BigDecimal("50.00"));
        itemRequest.setTaxRate(new BigDecimal("10"));

        InvoiceItemResponseDto itemResponse = new InvoiceItemResponseDto();
        itemResponse.setItemId(15L);
        itemResponse.setInvoiceId(10L);
        itemResponse.setDescription("Setup Fee");
        itemResponse.setQuantity(new BigDecimal("1"));
        itemResponse.setUnitPrice(new BigDecimal("50.00"));
        itemResponse.setTaxRate(new BigDecimal("10"));
        itemResponse.setAmount(new BigDecimal("50.00"));

        when(invoiceItemService.addInvoiceItem(eq(10L), any(InvoiceItemRequestDto.class)))
                .thenReturn(itemResponse);

        mockMvc.perform(post("/api/invoices/10/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(itemRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemId").value(15L))
                .andExpect(jsonPath("$.amount").value(50.00));
    }
}
