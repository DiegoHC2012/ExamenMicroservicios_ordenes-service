package com.examen.ordenesservice.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class ProductosClient {

    private final RestClient restClient;

    public ProductosClient(RestClient.Builder loadBalancedRestClientBuilder) {
        this.restClient = loadBalancedRestClientBuilder
                .baseUrl("http://productos-service")
                .build();
    }

    /**
     * Returns the producto map if found, or null if the product does not exist.
     *
     * @param productoId MongoDB ObjectId of the product
     * @return producto as a Map, or null
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> findById(String productoId) {
        try {
            return restClient.get()
                    .uri("/productos/{id}", productoId)
                    .retrieve()
                    .body(Map.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }
}
