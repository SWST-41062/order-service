package com.assignment.order.client;

import com.assignment.order.dto.ProductResponse;
import com.assignment.order.exception.DependencyUnavailableException;
import com.assignment.order.exception.ProductNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ProductClient {

    private final RestClient productRestClient;

    public ProductClient(RestClient productRestClient) {
        this.productRestClient = productRestClient;
    }

    public ProductResponse getProduct(Long productId) {
        try {
            ProductResponse product = productRestClient.get()
                    .uri("/products/{productId}", productId)
                    .retrieve()
                    .onStatus(
                            status -> status.value() == 404,
                            (request, response) -> { throw new ProductNotFoundException(productId); }
                    )
                    .body(ProductResponse.class);

            if (product == null) {
                throw new DependencyUnavailableException("Product Service returned an empty response");
            }
            return product;
        } catch (ProductNotFoundException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new DependencyUnavailableException("Product Service is unavailable", exception);
        }
    }
}
