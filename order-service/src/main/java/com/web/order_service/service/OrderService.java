package com.web.order_service.service;

import com.web.order_service.dto.OrderRequest;
import com.web.order_service.model.Order;

public interface OrderService {
    String placeOrder(OrderRequest orderRequest);
}
