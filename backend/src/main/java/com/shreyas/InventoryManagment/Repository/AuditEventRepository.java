
package com.shreyas.InventoryManagment.Repository;

import com.shreyas.InventoryManagment.entity.AuditEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    @Query("SELECT a FROM AuditEvent a WHERE " +
            "(:actor     IS NULL OR LOWER(a.actorUsername) LIKE LOWER(CONCAT('%', :actor, '%'))) AND " +
            "(:action    IS NULL OR a.action = :action) AND " +
            "(:entity    IS NULL OR a.entityType = :entity) AND " +
            "(:from      IS NULL OR a.createdAt >= :from) AND " +
            "(:to        IS NULL OR a.createdAt <= :to) " +
            "ORDER BY a.createdAt DESC")
    Page<AuditEvent> search(
            @Param("actor")  String actor,
            @Param("action") String action,
            @Param("entity") String entity,
            @Param("from") LocalDateTime from,
            @Param("to")     LocalDateTime to,
            Pageable pageable);
}