package edu.yeditepe.comp301.vehicle.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Component
public class PartsInventoryClient {
    private final RestClient client;

    public PartsInventoryClient(RestClient.Builder b, @Value("${parts.inventory.base-url}") String url) {
        client = b.baseUrl(url).build();
    }

    public PartResponse getPart(Long id) {
        return call(() -> client.get().uri("/api/parts/{id}", id).retrieve().body(PartResponse.class));
    }

    public AvailabilityResponse checkAvailability(Long id, int quantity) {
        return call(() -> client.get().uri("/api/parts/{id}/availability?quantity={quantity}", id, quantity).retrieve().body(AvailabilityResponse.class));
    }

    private <T> T call(java.util.function.Supplier<T> action) {
        try {
            T result = action.get();
            if (result == null)
                throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, "Empty inventory response");
            return result;
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Part not found");
        } catch (org.springframework.web.client.RestClientException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE, "Inventory unavailable", e);
        }
    }

    public record PartResponse(Long id, String partName, BigDecimal unitPrice, int availableQuantity) {
    }

    public record AvailabilityResponse(Long partId, int requestedQuantity, int availableQuantity, boolean available) {
    }
}