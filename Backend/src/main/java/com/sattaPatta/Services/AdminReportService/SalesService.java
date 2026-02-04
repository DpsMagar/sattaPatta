package com.sattaPatta.Services.AdminReportService;

import com.sattaPatta.DTO.Admin.DashboardResponseDTO;
import com.sattaPatta.Repositories.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalesService {

    @Autowired
    private ItemRepository itemRepository;

    public DashboardResponseDTO getDashboardInfo() {

        DashboardResponseDTO dashboardResponseDTO= new DashboardResponseDTO();
        List<DashboardResponseDTO.Orders> orders= itemRepository.getDashboardInfo();
        dashboardResponseDTO.setOrdersList(orders);

        return dashboardResponseDTO;
    }
}
