package com.shreyas.InventoryManagment.Reporitory;

import com.shreyas.InventoryManagment.entity.SaleItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleItemRepository extends JpaRepository<SaleItem, Integer> {

    @Query("SELECT si.medicine.name, SUM(si.quantitySold) as totalSold " +
            "FROM SaleItem si GROUP BY si.medicine.medicineId, si.medicine.name " +
            "ORDER BY totalSold DESC")
    List<Object[]> findTopSellingMedicines(Pageable pageable);

    @Query("SELECT si FROM SaleItem si WHERE si.sale.saleId = :saleId")
    List<SaleItem> findBySaleId(Integer saleId);
}