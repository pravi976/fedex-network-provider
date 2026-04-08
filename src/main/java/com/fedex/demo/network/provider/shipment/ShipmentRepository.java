package com.fedex.demo.network.provider.shipment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ShipmentRepository extends JpaRepository<ShipmentEntity, UUID> {
    Page<ShipmentEntity> findByOriginAndDestinationAndServiceType(String origin, String destination, String serviceType, Pageable pageable);
}
