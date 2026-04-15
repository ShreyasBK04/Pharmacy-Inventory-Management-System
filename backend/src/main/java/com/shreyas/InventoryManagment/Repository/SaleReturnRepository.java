package com.shreyas.InventoryManagment.Repository;

import com.shreyas.InventoryManagment.entity.SaleReturn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleReturnRepository extends JpaRepository<SaleReturn, Integer> {

    @Query("SELECT r FROM SaleReturn r WHERE r.originalSale.saleId = :saleId ORDER BY r.returnDate DESC")
    List<SaleReturn> findBySaleId(@Param("saleId") Integer saleId);

    @Query("SELECT r FROM SaleReturn r WHERE r.customer.customerId = :customerId ORDER BY r.returnDate DESC")
    List<SaleReturn> findByCustomerId(@Param("customerId") Integer customerId);
}