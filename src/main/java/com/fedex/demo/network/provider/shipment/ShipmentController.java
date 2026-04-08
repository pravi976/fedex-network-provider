package com.fedex.demo.network.provider.shipment;

import com.fedex.demo.network.provider.shipment.dto.SupplyChainDtos;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
public class ShipmentController {
    private final ShipmentRepository shipmentRepository;

    public ShipmentController(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    @GetMapping("/api/supply/shipments/{shipmentId}")
    public SupplyChainDtos.ShipmentDetailsResponse getShipment(@PathVariable UUID shipmentId, @RequestParam(defaultValue = "false") boolean includeTimeline, @RequestParam(defaultValue = "false") boolean includeCustoms) {
        ShipmentEntity s = shipmentRepository.findById(shipmentId).orElseThrow();
        List<SupplyChainDtos.TimelineEventDto> timeline = includeTimeline
                ? List.of(new SupplyChainDtos.TimelineEventDto("PICKED_UP", "Shipment picked up from origin", "MEMHUB", Instant.parse("2026-04-06T10:30:00Z"), "COMPLETED"))
                : List.of();
        List<SupplyChainDtos.CustomsDocumentDto> docs = includeCustoms
                ? List.of(new SupplyChainDtos.CustomsDocumentDto("COMMERCIAL_INVOICE", "INV-778899", "US", LocalDate.parse("2026-04-06"), Map.of("key", "broker:FastClear")))
                : List.of();
        return new SupplyChainDtos.ShipmentDetailsResponse(
                s.getId(), s.getTrackingNumber(), s.getServiceType(), s.getOrigin(), s.getDestination(), s.getStatus(),
                new SupplyChainDtos.PartyDto("Global Pharma Inc", "********", "Asha Nair", new SupplyChainDtos.AddressDto("3620 Hacks Cross Rd", "Memphis", "TN", "38125", "US")),
                new SupplyChainDtos.PartyDto("Global Pharma Inc", "********", "Asha Nair", new SupplyChainDtos.AddressDto("3620 Hacks Cross Rd", "Memphis", "TN", "38125", "US")),
                List.of(new SupplyChainDtos.PackageLineDto("PKG-1001", 22.5, 80, 40, 35, 12500, false)),
                timeline,
                docs,
                Map.of("key", "temp-control-2-8C"),
                Instant.parse("2026-04-06T10:30:00Z"));
    }

    @PostMapping("/api/supply/shipments/quote")
    public SupplyChainDtos.QuoteResponse quoteShipment(@RequestBody SupplyChainDtos.QuoteRequest request) {
        return new SupplyChainDtos.QuoteResponse("Q-445566", 2849.75, "USD", LocalDate.parse("2026-04-06"), Map.of("key", 199.95), List.of("pricing subject to customs review"));
    }

    @PostMapping("/api/supply/shipments")
    @ResponseStatus(HttpStatus.CREATED)
    public SupplyChainDtos.CreateShipmentResponse createShipment(@RequestBody SupplyChainDtos.CreateShipmentRequest request) {
        ShipmentEntity s = new ShipmentEntity();
        s.setId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        s.setTrackingNumber(request.trackingNumber());
        s.setOrigin("MEM");
        s.setDestination("LHR");
        s.setServiceType(request.serviceType());
        s.setStatus("BOOKED");
        s.setCurrentFacility("MEM-EXPORT");
        s.setLastUpdated(Instant.parse("2026-04-06T10:30:00Z"));
        shipmentRepository.save(s);
        return new SupplyChainDtos.CreateShipmentResponse(s.getId(), s.getTrackingNumber(), s.getStatus(), Instant.parse("2026-04-06T10:30:00Z"), Map.of("key", "label+invoice"));
    }

    @PostMapping("/api/supply/shipments/{shipmentId}/hold")
    public SupplyChainDtos.ShipmentStatusResponse holdShipment(@PathVariable UUID shipmentId, @RequestBody SupplyChainDtos.HoldRequest request) {
        ShipmentEntity s = shipmentRepository.findById(shipmentId).orElseThrow();
        s.setStatus("ON_HOLD");
        s.setCurrentFacility("LHR-IMPORT");
        s.setLastUpdated(Instant.parse("2026-04-06T10:30:00Z"));
        shipmentRepository.save(s);
        return new SupplyChainDtos.ShipmentStatusResponse(s.getId(), s.getTrackingNumber(), s.getStatus(), s.getLastUpdated(), s.getCurrentFacility(), List.of("root.flags[0]-value"));
    }

    @GetMapping("/api/supply/shipments/search")
    public SupplyChainDtos.ShipmentSearchResponse search(@RequestParam String origin, @RequestParam String destination, @RequestParam String serviceType, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        var paged = shipmentRepository.findByOriginAndDestinationAndServiceType(origin, destination, serviceType, PageRequest.of(page, size));
        var results = paged.getContent().stream().map(it -> new SupplyChainDtos.SearchResultItem(it.getId(), it.getTrackingNumber(), it.getOrigin(), it.getDestination(), it.getServiceType(), it.getStatus(), it.getLastUpdated())).toList();
        return new SupplyChainDtos.ShipmentSearchResponse((int) paged.getTotalElements(), page, size, results);
    }
}