package com.shreyas.InventoryManagment.entity;

import com.shreyas.InventoryManagment.entity.AlertType;
import com.shreyas.InventoryManagment.entity.Medicine;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_alerts", indexes = {
        @Index(name = "idx_type", columnList = "alert_type"),
        @Index(name = "idx_resolved", columnList = "is_resolved")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "medicine")
@EqualsAndHashCode(exclude = "medicine")
public class StockAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer alertId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertType alertType;

    @Column(length = 255)
    private String message;

    @Column(nullable = false)
    private Boolean isResolved;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (isResolved == null) {
            isResolved = false;
        }
    }
}