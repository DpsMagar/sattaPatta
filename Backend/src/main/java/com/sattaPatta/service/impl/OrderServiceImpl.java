package com.sattaPatta.service.impl;

import com.sattaPatta.dto.RecentOrderDto;
import com.sattaPatta.entity.CustomerOrder;
import com.sattaPatta.repository.CustomerOrderRepository;
import com.sattaPatta.service.OrderService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final CustomerOrderRepository customerOrderRepository;

    public OrderServiceImpl(CustomerOrderRepository customerOrderRepository) {
        this.customerOrderRepository = customerOrderRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecentOrderDto> recentOrders(int limit) {
        return customerOrderRepository.findAll(PageRequest.of(0, limit, org.springframework.data.domain.Sort.by("orderedAt").descending()))
                .stream()
                .map(this::toDto)
                .toList();
    }

    private RecentOrderDto toDto(CustomerOrder order) {
        return new RecentOrderDto(
                order.getOrderNumber(),
                order.getCustomerName(),
                order.getTotal(),
                order.getMarketplaceFee(),
                order.getStatus(),
                order.getOrderedAt()
        );
    }
}
