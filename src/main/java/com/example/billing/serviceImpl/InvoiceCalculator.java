package com.example.billing.serviceImpl;

import com.example.billing.dto.InvoiceRequestDto;
import com.example.billing.entity.Invoice;
import com.example.billing.entity.InvoiceItem;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Shared calculation and validation helpers for invoice totals.
 */
@Component
public class InvoiceCalculator {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    public void validateDates(InvoiceRequestDto request) {
        if (request.getBillingPeriodStart() != null
                && request.getBillingPeriodEnd() != null
                && request.getBillingPeriodEnd().isBefore(request.getBillingPeriodStart())) {
            throw new IllegalArgumentException("Billing period end date cannot be before start date");
        }
        if (request.getIssueDate() != null
                && request.getDueDate() != null
                && request.getDueDate().isBefore(request.getIssueDate())) {
            throw new IllegalArgumentException("Due date cannot be before issue date");
        }
    }

    public void recalculateFromItems(Invoice invoice, List<InvoiceItem> items) {
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal taxAmount = BigDecimal.ZERO;

        if (items != null) {
            for (InvoiceItem item : items) {
                BigDecimal lineAmount = defaultZero(item.getAmount());
                BigDecimal taxRate = defaultZero(item.getTaxRate());
                BigDecimal lineTax = lineAmount
                        .multiply(taxRate)
                        .divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);

                subtotal = subtotal.add(lineAmount);
                taxAmount = taxAmount.add(lineTax);
            }
        }

        BigDecimal discount = defaultZero(invoice.getDiscount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal scaledSubtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal scaledTax = taxAmount.setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = scaledSubtotal.subtract(discount).add(scaledTax).setScale(2, RoundingMode.HALF_UP);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            total = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        invoice.setSubtotal(scaledSubtotal);
        invoice.setDiscount(discount);
        invoice.setTaxAmount(scaledTax);
        invoice.setTotalAmount(total);
    }

    public void applySummaryAmounts(Invoice invoice, InvoiceRequestDto request) {
        BigDecimal subtotal = defaultZero(request.getSubtotal()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = defaultZero(request.getDiscount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal taxAmount = defaultZero(request.getTaxAmount()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal totalAmount = request.getTotalAmount() != null
                ? request.getTotalAmount().setScale(2, RoundingMode.HALF_UP)
                : subtotal.subtract(discount).add(taxAmount).setScale(2, RoundingMode.HALF_UP);
        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            totalAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        invoice.setSubtotal(subtotal);
        invoice.setDiscount(discount);
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(totalAmount);
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
