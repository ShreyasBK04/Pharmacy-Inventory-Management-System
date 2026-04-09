package com.shreyas.InventoryManagment.Reporitory;

import com.shreyas.InventoryManagment.entity.StockAlert;
import com.shreyas.InventoryManagment.entity.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StockAlertRepository extends JpaRepository<StockAlert, Integer> {

    List<StockAlert> findByIsResolvedFalse();

    List<StockAlert> findByAlertTypeAndIsResolvedFalse(AlertType alertType);

    @Query("SELECT sa FROM StockAlert sa WHERE sa.medicine.medicineId = :medicineId")
    List<StockAlert> findByMedicineId(@Param("medicineId") Integer medicineId);
}