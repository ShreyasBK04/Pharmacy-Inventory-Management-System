package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Repository.*;
import com.shreyas.InventoryManagment.dto.CreateReturnRequest;
import com.shreyas.InventoryManagment.dto.ReturnResponse;
import com.shreyas.InventoryManagment.entity.*;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ReturnService {

    @Autowired private SaleRepository       saleRepository;
    @Autowired private SaleItemRepository   saleItemRepository;
    @Autowired private SaleReturnRepository returnRepository;
    @Autowired private BatchRepository      batchRepository;
    @Autowired private MedicineRepository   medicineRepository;
    @Autowired private UserRepository       userRepository;
    @Autowired private CustomerRepository   customerRepository;
    @Autowired private AuditService         auditService;

    @Transactional
    public ReturnResponse processReturn(CreateReturnRequest request, String username) {
        Sale sale = saleRepository.findById(request.getSaleId())
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found: " + request.getSaleId()));

        User processedBy = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        Map<Integer, Integer> alreadyReturned = returnRepository.findBySaleId(sale.getSaleId()).stream()
                .flatMap(r -> r.getReturnItems().stream())
                .collect(Collectors.groupingBy(
                        ri -> ri.getOriginalSaleItem().getSaleItemId(),
                        Collectors.summingInt(SaleReturnItem::getQuantityReturned)));

        BigDecimal totalRefundSubtotal = BigDecimal.ZERO;
        BigDecimal totalRefundGst      = BigDecimal.ZERO;
        List<SaleReturnItem> returnItems = new ArrayList<>();
        List<String> itemSummary        = new ArrayList<>();

        for (CreateReturnRequest.ReturnItemRequest itemReq : request.getItems()) {
            SaleItem saleItem = saleItemRepository.findById(itemReq.getSaleItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("SaleItem not found: " + itemReq.getSaleItemId()));

            if (!saleItem.getSale().getSaleId().equals(sale.getSaleId()))
                throw new IllegalArgumentException("SaleItem does not belong to sale #" + sale.getSaleId());

            int maxReturnable = saleItem.getQuantitySold()
                    - alreadyReturned.getOrDefault(saleItem.getSaleItemId(), 0);
            if (itemReq.getQuantityReturned() > maxReturnable)
                throw new IllegalArgumentException("Cannot return " + itemReq.getQuantityReturned()
                        + " of " + saleItem.getMedicine().getName() + ". Max returnable: " + maxReturnable);

            Batch batch = saleItem.getBatch();
            batch.setQuantity(batch.getQuantity() + itemReq.getQuantityReturned());
            batchRepository.save(batch);

            Medicine medicine = saleItem.getMedicine();
            medicine.setQuantityInStock(medicine.getQuantityInStock() + itemReq.getQuantityReturned());
            medicineRepository.save(medicine);

            BigDecimal unitPrice      = saleItem.getUnitPrice();
            BigDecimal gstRate        = saleItem.getGstRate();
            BigDecimal refundSubtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantityReturned()));
            BigDecimal refundGst      = refundSubtotal.multiply(gstRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal refundTotal    = refundSubtotal.add(refundGst);

            totalRefundSubtotal = totalRefundSubtotal.add(refundSubtotal);
            totalRefundGst      = totalRefundGst.add(refundGst);
            itemSummary.add(itemReq.getQuantityReturned() + "× " + medicine.getName());

            returnItems.add(SaleReturnItem.builder()
                    .originalSaleItem(saleItem)
                    .quantityReturned(itemReq.getQuantityReturned())
                    .unitPrice(unitPrice).gstRate(gstRate)
                    .refundSubtotal(refundSubtotal).refundGstAmount(refundGst)
                    .refundTotal(refundTotal)
                    .build());
        }

        BigDecimal grandRefund = totalRefundSubtotal.add(totalRefundGst);
        Customer customer = sale.getCustomer();
        int pointsDeducted = 0;
        if (customer != null) {
            pointsDeducted = grandRefund.divide(BigDecimal.valueOf(100), 0, RoundingMode.DOWN).intValue();
            customer.setLoyaltyPoints(Math.max(0, customer.getLoyaltyPoints() - pointsDeducted));
            customer.setTotalPurchaseAmount(customer.getTotalPurchaseAmount().subtract(grandRefund).max(BigDecimal.ZERO));
            customerRepository.save(customer);
        }

        SaleReturn saleReturn = SaleReturn.builder()
                .originalSale(sale).customer(customer).processedBy(processedBy)
                .reason(request.getReason())
                .refundAmount(grandRefund).refundGstAmount(totalRefundGst)
                .loyaltyPointsDeducted(pointsDeducted)
                .build();
        saleReturn = returnRepository.save(saleReturn);

        final SaleReturn saved = saleReturn;
        returnItems.forEach(ri -> ri.setSaleReturn(saved));
        saved.setReturnItems(returnItems);
        returnRepository.save(saved);


        auditService.log(username, "RETURN_PROCESSED", "SaleReturn", saved.getReturnId(),
                "Return #" + saved.getReturnId() + " for Sale #" + sale.getSaleId()
                        + " — " + String.join(", ", itemSummary)
                        + " | refund ₹" + grandRefund
                        + (request.getReason() != null ? " | reason: " + request.getReason() : ""));

        return toResponse(saved);
    }

    public ReturnResponse getReturnById(Integer id) {
        return toResponse(returnRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Return not found: " + id)));
    }

    public List<ReturnResponse> getReturnsBySale(Integer saleId) {
        return returnRepository.findBySaleId(saleId).stream().map(this::toResponse).collect(Collectors.toList());
    }

    private ReturnResponse toResponse(SaleReturn r) {
        Customer c = r.getCustomer();
        List<ReturnResponse.ReturnItemResponse> items = r.getReturnItems() == null ? List.of()
                : r.getReturnItems().stream().map(ri -> {
            SaleItem si = ri.getOriginalSaleItem();
            return ReturnResponse.ReturnItemResponse.builder()
                    .returnItemId(ri.getReturnItemId()).saleItemId(si.getSaleItemId())
                    .medicineId(si.getMedicine().getMedicineId()).medicineName(si.getMedicine().getName())
                    .batchNumber(si.getBatch().getBatchNumber()).quantityReturned(ri.getQuantityReturned())
                    .unitPrice(ri.getUnitPrice()).gstRate(ri.getGstRate())
                    .refundSubtotal(ri.getRefundSubtotal()).refundGstAmount(ri.getRefundGstAmount())
                    .refundTotal(ri.getRefundTotal())
                    .build();
        }).collect(Collectors.toList());

        return ReturnResponse.builder()
                .returnId(r.getReturnId()).originalSaleId(r.getOriginalSale().getSaleId())
                .processedBy(r.getProcessedBy().getUsername()).returnDate(r.getReturnDate())
                .reason(r.getReason())
                .customerId(c != null ? c.getCustomerId() : null)
                .customerName(c != null ? c.getName() : null)
                .refundSubtotal(r.getRefundAmount().subtract(r.getRefundGstAmount()))
                .refundGstAmount(r.getRefundGstAmount()).refundAmount(r.getRefundAmount())
                .loyaltyPointsDeducted(r.getLoyaltyPointsDeducted())
                .items(items).build();
    }
}