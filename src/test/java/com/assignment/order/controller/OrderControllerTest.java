package com.assignment.order.controller;

import com.assignment.order.dto.CreateOrderRequest;
import com.assignment.order.dto.OrderResponse;
import com.assignment.order.exception.DependencyUnavailableException;
import com.assignment.order.exception.ProductNotFoundException;
import com.assignment.order.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private OrderService orderService;

    @Test
    void createsOrder() throws Exception {
        when(orderService.create(any(CreateOrderRequest.class)))
                .thenReturn(new OrderResponse(42L, "customer-1", 7L, "Keyboard", 2,
                        new BigDecimal("151.00")));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateOrderRequest("customer-1", 7L, 2))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderId").value(42))
                .andExpect(jsonPath("$.totalPrice").value(151.00));
    }

    @Test
    void rejectsInvalidOrder() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"\",\"productId\":7,\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void returnsNotFoundWhenProductIsMissing() throws Exception {
        when(orderService.create(any(CreateOrderRequest.class))).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"customer-1\",\"productId\":99,\"quantity\":1}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Product 99 was not found"));
    }

    @Test
    void returnsUnavailableWhenProductServiceFails() throws Exception {
        when(orderService.create(any(CreateOrderRequest.class)))
                .thenThrow(new DependencyUnavailableException("Product Service is unavailable"));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"customer-1\",\"productId\":7,\"quantity\":1}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }
}
