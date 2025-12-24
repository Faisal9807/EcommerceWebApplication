package com.web.product_service;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.web.product_service.dto.ProductRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Testcontainers
@AutoConfigureMockMvc
class ProductServiceApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Container
	static MongoDBContainer mongoDBContainer =
			new MongoDBContainer("mongo:4.4.2");

	@DynamicPropertySource
	static void setProperties(DynamicPropertyRegistry registry) {
		registry.add(
				"spring.data.mongodb.uri",
				mongoDBContainer::getReplicaSetUrl
		);
	}

	@Test
	void shouldCreateProduct() throws Exception {

		ProductRequest productRequest = ProductRequest.builder()
				.name("iphone 13")
				.description("iphone 13")
				.price(BigDecimal.valueOf(1200))
				.build();

		mockMvc.perform(
				MockMvcRequestBuilders.post("/api/product/CreateProduct")
						.contentType(MediaType.APPLICATION_JSON)
						.content(objectMapper.writeValueAsString(productRequest))
		).andExpect(status().isCreated());
	}

	@Test
	void shouldGetAllProducts() throws Exception {
		// 1️⃣ First create a product (reuse POST logic)
		ProductRequest productRequest=ProductRequest.builder()
				.name("IPhone 17")
				.description("I phone 17")
				.price(BigDecimal.valueOf(82999))
				.build();
		mockMvc.perform(MockMvcRequestBuilders.post("/api/product/CreateProduct")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(productRequest))
		).andExpect(status().isCreated());

		// 2️⃣ Call GET API
		mockMvc.perform(MockMvcRequestBuilders.get("/api/product/GetAllProducts")
				.contentType(MediaType.APPLICATION_JSON)
		)
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].name").value("IPhone 17"))
				.andExpect(jsonPath("$[0].price").value(82999));

	}
}
