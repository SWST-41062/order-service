package com.assignment.order.client;

import com.assignment.order.dto.ProductResponse;
import com.assignment.order.exception.DependencyUnavailableException;
import com.assignment.order.exception.ProductNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class ProductClientTest {

    private MockRestServiceServer server;
    private ProductClient productClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://product-service");
        server = MockRestServiceServer.bindTo(builder).build();
        productClient = new ProductClient(builder.build());
    }

    @Test
    void returnsProduct() {
        server.expect(requestTo("http://product-service/products/7"))
                .andRespond(withSuccess(
                        "{\"productId\":7,\"name\":\"Keyboard\",\"unitPrice\":75.50}",
                        MediaType.APPLICATION_JSON
                ));

        ProductResponse product = productClient.getProduct(7L);

        assertThat(product.name()).isEqualTo("Keyboard");
        assertThat(product.unitPrice()).isEqualByComparingTo("75.50");
        server.verify();
    }

    @Test
    void mapsNotFoundResponse() {
        server.expect(requestTo("http://product-service/products/99"))
                .andRespond(withStatus(NOT_FOUND));

        assertThatThrownBy(() -> productClient.getProduct(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessage("Product 99 was not found");
    }

    @Test
    void mapsServerFailure() {
        server.expect(requestTo("http://product-service/products/7"))
                .andRespond(withStatus(INTERNAL_SERVER_ERROR));

        assertThatThrownBy(() -> productClient.getProduct(7L))
                .isInstanceOf(DependencyUnavailableException.class)
                .hasMessage("Product Service is unavailable");
    }

    @Test
    void rejectsEmptyResponse() {
        server.expect(requestTo("http://product-service/products/7"))
                .andRespond(withSuccess());

        assertThatThrownBy(() -> productClient.getProduct(7L))
                .isInstanceOf(DependencyUnavailableException.class)
                .hasMessage("Product Service returned an empty response");
    }
}

