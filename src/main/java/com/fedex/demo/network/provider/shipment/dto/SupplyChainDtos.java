package com.fedex.demo.network.provider.shipment.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class SupplyChainDtos {
    private SupplyChainDtos() {
    }

    public record AddressDto(String line1, String city, String state, String postalCode, String country) {}
    public record PartyDto(String name, String accountNumber, String contactName, AddressDto address) {}
    public record PackageLineDto(String packageId, double weightKg, int lengthCm, int widthCm, int heightCm, double declaredValueUsd, boolean hazardous) {}
    public record TimelineEventDto(String eventCode, String eventDescription, String facilityCode, Instant occurredAt, String status) {}
    public record CustomsDocumentDto(String documentType, String documentNumber, String issuerCountry, LocalDate issuedAt, Map<String, String> metadata) {}
    public record ShipmentDetailsResponse(UUID shipmentId, String trackingNumber, String serviceType, String origin, String destination, String status, PartyDto shipper, PartyDto recipient, List<PackageLineDto> packages, List<TimelineEventDto> timeline, List<CustomsDocumentDto> customsDocuments, Map<String, String> attributes, Instant estimatedDeliveryAt) {}
    public record QuoteRequest(String origin, String destination, String serviceType, int pieces, double totalWeightKg, double declaredValueUsd, LocalDate pickupDate, Map<String, Integer> dimensionsCm) {}
    public record QuoteResponse(String quoteId, double estimatedPriceUsd, String currency, LocalDate commitDate, Map<String, Double> surcharges, List<String> warnings) {}
    public record CreateShipmentRequest(String trackingNumber, String serviceType, LocalDate shipDate, PartyDto shipper, PartyDto recipient, List<PackageLineDto> packages, List<String> specialServices, Map<String, String> references) {}
    public record CreateShipmentResponse(UUID shipmentId, String trackingNumber, String status, Instant createdAt, Map<String, String> documents) {}
    public record HoldRequest(String reason, String requestedBy, Instant holdUntil) {}
    public record ShipmentStatusResponse(UUID shipmentId, String trackingNumber, String status, Instant lastUpdated, String currentFacility, List<String> flags) {}
    public record SearchResultItem(UUID shipmentId, String trackingNumber, String origin, String destination, String serviceType, String status, Instant lastUpdated) {}
    public record ShipmentSearchResponse(int total, int page, int size, List<SearchResultItem> results) {}
}