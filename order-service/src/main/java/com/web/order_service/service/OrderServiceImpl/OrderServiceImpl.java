package com.web.order_service.service.OrderServiceImpl;

import com.web.order_service.dto.InventoryResponse;
import com.web.order_service.dto.OrderLineItemDto;
import com.web.order_service.dto.OrderRequest;
import com.web.order_service.event.OrderPlaceEvent;
import com.web.order_service.model.Order;
import com.web.order_service.model.OrderLineItem;
import com.web.order_service.repository.OrderRepository;
import com.web.order_service.service.OrderService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@Transactional
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private final WebClient.Builder webClientBuilder;
    @Autowired
    private final KafkaTemplate<String,OrderPlaceEvent> kafkaTemplate;


    @Override
    public String placeOrder(OrderRequest orderRequest) {
        Order order=new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        List<OrderLineItem> orderLineItems=orderRequest.getOrderLineItemDtoList()
                .stream()
                .map(this::mapToDto)
                .toList();
        order.setOrderLineItemList(orderLineItems);


        // call inventory service ,and place order if product is in stock

        List<String> skuCodes=order.getOrderLineItemList().stream()
                .map(OrderLineItem::getSkuCode)
                .toList();


        InventoryResponse[] inventoryResponses=webClientBuilder.build().get()
                 .uri("http://inventory-service/api/inventory"
                         ,uriBuilder -> uriBuilder.queryParam("skuCode",skuCodes).build())
                 .retrieve()
                 .bodyToMono(InventoryResponse[].class)
                 .block();

        boolean allProductIsInStock= Arrays.stream(inventoryResponses).allMatch(InventoryResponse::getIsInStock);

        if(Boolean.TRUE.equals(allProductIsInStock)){
            orderRepository.save(order);
            kafkaTemplate.send("notificationTopic",new OrderPlaceEvent(order.getOrderNumber()));
            return "Order Place SuccessFully";
        }
        else{
            throw new IllegalArgumentException("Product is out of Stock, Please try again later");
        }

    }

    private OrderLineItem mapToDto(OrderLineItemDto orderLineItemDto) {
        OrderLineItem orderLineItem=new OrderLineItem();
        orderLineItem.setPrice(orderLineItemDto.getPrice());
        orderLineItem.setQuantity(orderLineItemDto.getQuantity());
        orderLineItem.setSkuCode(orderLineItemDto.getSkuCode());
        return orderLineItem;
    }

}
