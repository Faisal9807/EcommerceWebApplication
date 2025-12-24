package com.web.inventory_service.service;

import org.springframework.stereotype.Service;

public interface InventoryService {
    boolean isInStock(String skuCode);
}
