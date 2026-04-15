package com.shreyas.InventoryManagment.Repository;

import com.shreyas.InventoryManagment.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Integer> {

    @Query("SELECT b FROM Batch b WHERE b.medicine.medicineId = :medicineId")
    List<Batch> findByMedicineId(@Param("medicineId") Integer medicineId);

    @Query("SELECT b FROM Batch b WHERE b.expiryDate >= CURRENT_DATE AND b.expiryDate <= :expiryDate AND b.quantity > 0")
    List<Batch> findExpiringBatches(@Param("expiryDate") LocalDate expiryDate);

    @Query("SELECT b FROM Batch b WHERE b.expiryDate < CURRENT_DATE")
    List<Batch> findExpiredBatches();
}