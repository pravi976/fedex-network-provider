package com.fedex.demo.network.provider;

import au.com.dius.pact.provider.junitsupport.State;
import com.fedex.cdc.provider.AbstractCdcLocalPactProviderVerificationTest;
import com.fedex.cdc.provider.CdcPactProviderVerification;
import com.fedex.demo.network.provider.shipment.ShipmentEntity;
import com.fedex.demo.network.provider.shipment.ShipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.UUID;

@CdcPactProviderVerification(provider = "fedex-network-provider")
class FedexNetworkProviderContractTest extends AbstractCdcLocalPactProviderVerificationTest {
    @Autowired
    private ShipmentRepository shipmentRepository;

    @BeforeEach
    void resetData() {
        shipmentRepository.deleteAll();
    }

    @State("shipment exists with multi-leg timeline and customs documents")
    void detailsState() { shipmentRepository.save(build("11111111-1111-1111-1111-111111111111", "776655443322", "IN_TRANSIT", "LHR-IMPORT")); }

    @State("pricing matrix exists for international priority lane")
    void quoteState() { }

    @State("shipment can be created for enterprise account")
    void createState() { }

    @State("active shipment can be placed on hold")
    void holdState() { shipmentRepository.save(build("11111111-1111-1111-1111-111111111111", "776655443322", "IN_TRANSIT", "LHR-IMPORT")); }

    @State("shipments exist for lane and service search")
    void searchState() {
        shipmentRepository.save(build("11111111-1111-1111-1111-111111111111", "776655443322", "IN_TRANSIT", "LHR-IMPORT"));
        shipmentRepository.save(build("22222222-2222-2222-2222-222222222222", "776655443323", "DEPARTED", "MEMHUB"));
    }

    private ShipmentEntity build(String id, String tracking, String status, String facility) {
        ShipmentEntity s = new ShipmentEntity();
        s.setId(UUID.fromString(id));
        s.setTrackingNumber(tracking);
        s.setOrigin("MEM");
        s.setDestination("LHR");
        s.setServiceType("INTERNATIONAL_PRIORITY");
        s.setStatus(status);
        s.setCurrentFacility(facility);
        s.setLastUpdated(Instant.parse("2026-04-02T10:15:00Z"));
        return s;
    }
}
