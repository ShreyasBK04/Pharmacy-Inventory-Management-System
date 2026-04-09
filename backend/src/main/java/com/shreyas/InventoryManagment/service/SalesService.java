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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SalesService {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private SaleItemRepository saleItemRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StockAlertService stockAlertService;

    @Transactional
    public SaleResponse createSale(CreateSaleRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<SaleItem> saleItems = new ArrayList<>();

        for (SaleItemRequest itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Medicine not found with id: " + itemReq.getMedicineId()));

            Batch batch = batchRepository.findById(itemReq.getBatchId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Batch not found with id: " + itemReq.getBatchId()));

            if (batch.getExpiryDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Cannot sell from expired batch: " + batch.getBatchNumber() +
                                " (expired: " + batch.getExpiryDate() + ")");
            }

            if (!batch.getMedicine().getMedicineId().equals(itemReq.getMedicineId())) {
                throw new IllegalArgumentException(
                        "Batch " + batch.getBatchNumber() + " does not belong to the specified medicine");
            }

            if (batch.getQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock in batch " + batch.getBatchNumber() +
                                ". Available: " + batch.getQuantity() + ", Requested: " + itemReq.getQuantity());
            }

            BigDecimal subtotal = medicine.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(subtotal);

            saleItems.add(SaleItem.builder()
                    .medicine(medicine)
                    .batch(batch)
                    .quantitySold(itemReq.getQuantity())
                    .unitPrice(medicine.getPrice())
                    .subtotal(subtotal)
                    .build());
        }

        Sale sale = Sale.builder()
                .user(user)
                .totalAmount(totalAmount)
                .build();
        sale = saleRepository.save(sale);

        List<SaleResponse.SaleItemResponse> itemResponses = new ArrayList<>();
        for (int i = 0; i < saleItems.size(); i++) {
            SaleItem item = saleItems.get(i);
            item.setSale(sale);

            Batch batch = item.getBatch();
            batch.setQuantity(batch.getQuantity() - item.getQuantitySold());
            batchRepository.save(batch);

            Medicine medicine = item.getMedicine();
            medicine.setQuantityInStock(medicine.getQuantityInStock() - item.getQuantitySold());
            medicine = medicineRepository.save(medicine);

            if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
                stockAlertService.checkAndCreateLowStockAlert(medicine);
                log.info("Low stock alert triggered for: {}", medicine.getName());
            }

            itemResponses.add(SaleResponse.SaleItemResponse.builder()
                    .saleItemId(item.getSaleItemId())
                    .medicineId(medicine.getMedicineId())
                    .medicineName(medicine.getName())
                    .batchNumber(batch.getBatchNumber())
                    .quantitySold(item.getQuantitySold())
                    .unitPrice(item.getUnitPrice())
                    .subtotal(item.getSubtotal())
                    .build());
        }

        log.info("Sale #{} created by {} for total ₹{}", sale.getSaleId(), username, totalAmount);

        return SaleResponse.builder()
                .saleId(sale.getSaleId())
                .soldBy(username)
                .saleDate(sale.getSaleDate())
                .totalAmount(sale.getTotalAmount())
                .items(itemResponses)
                .build();
    }

    public SaleResponse getSaleById(Integer saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + saleId));

        List<SaleItem> items = saleItemRepository.findBySaleId(saleId);

        List<SaleResponse.SaleItemResponse> itemResponses = items.stream()
                .map(item -> SaleResponse.SaleItemResponse.builder()
                        .saleItemId(item.getSaleItemId())
                        .medicineId(item.getMedicine().getMedicineId())
                        .medicineName(item.getMedicine().getName())
                        .batchNumber(item.getBatch().getBatchNumber())
                        .quantitySold(item.getQuantitySold())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return SaleResponse.builder()
                .saleId(sale.getSaleId())
                .soldBy(sale.getUser().getUsername())
                .saleDate(sale.getSaleDate())
                .totalAmount(sale.getTotalAmount())
                .items(itemResponses)
                .build();
    }

    public Page<Sale> getAllSales(Pageable pageable) {
        return saleRepository.findAll(pageable);
    }

    public Page<Sale> getSalesByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return saleRepository.findSalesByDateRange(start, end, pageable);
    }
}