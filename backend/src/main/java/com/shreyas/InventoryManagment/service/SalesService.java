package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Reporitory.*;
import com.shreyas.InventoryManagment.dto.CreateSaleRequest;
import com.shreyas.InventoryManagment.dto.SaleItemRequest;
import com.shreyas.InventoryManagment.dto.SaleResponse;
import com.shreyas.InventoryManagment.entity.*;
import com.shreyas.InventoryManagment.exception.InsufficientStockException;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SalesService {

    @Autowired private SaleRepository        saleRepository;
    @Autowired private SaleItemRepository    saleItemRepository;
    @Autowired private MedicineRepository    medicineRepository;
    @Autowired private BatchRepository       batchRepository;
    @Autowired private UserRepository        userRepository;
    @Autowired private CustomerRepository    customerRepository;
    @Autowired private StockAlertService     stockAlertService;
    @Autowired private CustomerService       customerService;

    @Transactional
    public SaleResponse createSale(CreateSaleRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        // Resolve optional customer
        Customer customer = null;
        if (request.getCustomerId() != null) {
            customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.getCustomerId()));
        }

        BigDecimal totalSubtotal = BigDecimal.ZERO;
        BigDecimal totalGst      = BigDecimal.ZERO;
        List<SaleItem> saleItems = new ArrayList<>();

        for (SaleItemRequest itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + itemReq.getMedicineId()));

            Batch batch = batchRepository.findById(itemReq.getBatchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Batch not found: " + itemReq.getBatchId()));

            if (batch.getExpiryDate().isBefore(LocalDate.now()))
                throw new IllegalArgumentException("Cannot sell from expired batch: " + batch.getBatchNumber());

            if (!batch.getMedicine().getMedicineId().equals(itemReq.getMedicineId()))
                throw new IllegalArgumentException("Batch " + batch.getBatchNumber() + " does not belong to this medicine");

            if (batch.getQuantity() < itemReq.getQuantity())
                throw new InsufficientStockException(
                        "Insufficient stock in batch " + batch.getBatchNumber() +
                                ". Available: " + batch.getQuantity() + ", Requested: " + itemReq.getQuantity());

            BigDecimal unitPrice       = medicine.getPrice();
            BigDecimal gstRate         = medicine.getGstRate();
            BigDecimal subtotal        = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            BigDecimal gstAmount       = subtotal.multiply(gstRate).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal subtotalWithGst = subtotal.add(gstAmount);

            totalSubtotal = totalSubtotal.add(subtotal);
            totalGst      = totalGst.add(gstAmount);

            saleItems.add(SaleItem.builder()
                    .medicine(medicine).batch(batch)
                    .quantitySold(itemReq.getQuantity())
                    .unitPrice(unitPrice).gstRate(gstRate)
                    .gstAmount(gstAmount).subtotal(subtotal)
                    .subtotalWithGst(subtotalWithGst)
                    .build());
        }

        BigDecimal grandTotal = totalSubtotal.add(totalGst);

        Sale sale = Sale.builder()
                .user(user)
                .customer(customer)
                .subtotalAmount(totalSubtotal)
                .totalGstAmount(totalGst)
                .totalAmount(grandTotal)
                .build();
        sale = saleRepository.save(sale);

        List<SaleResponse.SaleItemResponse> itemResponses = new ArrayList<>();

        for (SaleItem item : saleItems) {
            item.setSale(sale);

            Batch batch = item.getBatch();
            batch.setQuantity(batch.getQuantity() - item.getQuantitySold());
            batchRepository.save(batch);

            Medicine medicine = item.getMedicine();
            medicine.setQuantityInStock(medicine.getQuantityInStock() - item.getQuantitySold());
            medicine = medicineRepository.save(medicine);

            saleItemRepository.save(item);

            if (medicine.getQuantityInStock() < medicine.getReorderLevel())
                stockAlertService.checkAndCreateLowStockAlert(medicine);

            itemResponses.add(toItemResponse(item, medicine, batch));
        }

        // Award loyalty points to the customer
        if (customer != null) {
            customerService.recordPurchase(customer.getCustomerId(), grandTotal);
        }

        log.info("Sale #{} by {} | customer={} | subtotal=₹{} gst=₹{} total=₹{}",
                sale.getSaleId(), username,
                customer != null ? customer.getName() : "walk-in",
                totalSubtotal, totalGst, grandTotal);

        return toSaleResponse(sale, itemResponses);
    }

    public SaleResponse getSaleById(Integer saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found: " + saleId));

        List<SaleItem> items = saleItemRepository.findBySaleId(saleId);
        List<SaleResponse.SaleItemResponse> itemResponses = items.stream()
                .map(i -> toItemResponse(i, i.getMedicine(), i.getBatch()))
                .collect(Collectors.toList());

        return toSaleResponse(sale, itemResponses);
    }

    public Page<Sale> getAllSales(Pageable pageable) {
        return saleRepository.findAll(pageable);
    }

    public Page<Sale> getSalesByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return saleRepository.findSalesByDateRange(start, end, pageable);
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private SaleResponse.SaleItemResponse toItemResponse(SaleItem item, Medicine medicine, Batch batch) {
        return SaleResponse.SaleItemResponse.builder()
                .saleItemId(item.getSaleItemId())
                .medicineId(medicine.getMedicineId())
                .medicineName(medicine.getName())
                .batchNumber(batch.getBatchNumber())
                .quantitySold(item.getQuantitySold())
                .unitPrice(item.getUnitPrice())
                .gstRate(item.getGstRate())
                .gstAmount(item.getGstAmount())
                .subtotal(item.getSubtotal())
                .subtotalWithGst(item.getSubtotalWithGst())
                .build();
    }

    private SaleResponse toSaleResponse(Sale sale, List<SaleResponse.SaleItemResponse> items) {
        Customer c = sale.getCustomer();
        return SaleResponse.builder()
                .saleId(sale.getSaleId())
                .soldBy(sale.getUser().getUsername())
                .saleDate(sale.getSaleDate())
                .customerId(c != null ? c.getCustomerId() : null)
                .customerName(c != null ? c.getName() : null)
                .customerPhone(c != null ? c.getPhone() : null)
                .subtotalAmount(sale.getSubtotalAmount())
                .totalGstAmount(sale.getTotalGstAmount())
                .totalAmount(sale.getTotalAmount())
                .items(items)
                .build();
    }
}