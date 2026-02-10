package com.sattaPatta.service;

import com.sattaPatta.dto.RecentOrderDto;

import java.util.List;

public interface OrderService {
    List<RecentOrderDto> recentOrders(int limit);
}
