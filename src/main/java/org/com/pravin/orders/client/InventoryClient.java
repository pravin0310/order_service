package org.com.pravin.orders.client;

import org.com.pravin.orders.dto.ReleaseStockRequest;
import org.com.pravin.orders.dto.ReserveStockRequest;
import org.com.pravin.orders.exception.InsufficientException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class InventoryClient {
    private final RestTemplate restTemplate;

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    public InventoryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void reserveStock(String productName, Integer quantity) {

        ReserveStockRequest request = new ReserveStockRequest();
        request.setProductName(productName);
        request.setQuantity(quantity);

        String url = inventoryServiceUrl + "/inventory/reserve";

        try {
            restTemplate.postForEntity(url, request, Void.class);
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.BAD_REQUEST) {
                throw new InsufficientException("Insufficient stock for product: " + productName);
            }
            throw new RuntimeException(
                    "Inventory service error: " + ex.getResponseBodyAsString()
            );
        }
    }

    public void releaseStock(String productName, Integer quantity) {

        ReleaseStockRequest request = new ReleaseStockRequest();
        request.setProductName(productName);
        request.setQuantity(quantity);

        String url = inventoryServiceUrl + "/inventory/release";

        try {
            restTemplate.postForEntity(url, request, Void.class);
        } catch (HttpClientErrorException ex) {
            throw new RuntimeException("Failed to release stock");
        }
    }

}
