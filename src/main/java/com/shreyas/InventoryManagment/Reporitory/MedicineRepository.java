package com.shreyas.InventoryManagment.Reporitory;

import com.shreyas.InventoryManagment.entity.Medicine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Integer> {
    Optional<Medicine> findByName(String name);
    Page<Medicine> findByNameContainingIgnoreCase(String name, Pageable pageable);
    Page<Medicine> findByCategory(String category, Pageable pageable);

    @Query("SELECT m FROM Medicine m WHERE m.quantityInStock < m.reorderLevel")
    List<Medicine> findLowStockMedicines();
}