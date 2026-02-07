package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.DashboardResponseDTO;
import com.sattaPatta.DTO.Admin.ProductListingAdminDTO;
import com.sattaPatta.Helper.ResponseHelper;
import com.sattaPatta.Services.AdminReportService.AdminInfoService;
import com.sattaPatta.Services.AdminReportService.ItemService;
import com.sattaPatta.Services.AdminReportService.SalesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class DashboardController {
    @Autowired
    private SalesService salesService;

    @Autowired
    private AdminInfoService adminInfoService;
    @Autowired
    private ItemService itemService;

    @GetMapping("/dashBoard")
    public ResponseEntity<DashboardResponseDTO> getDashboardInfo(){
        try{
            DashboardResponseDTO dashboardResponseDTO= salesService.getDashboardInfo();
            return ResponseEntity.ok(dashboardResponseDTO);
        } catch (Exception e) {
            throw new RuntimeException("Something went wrong!!");
        }
    }

    @GetMapping("/dashboard-products")
    public ResponseEntity<List<ProductListingAdminDTO>> getDashboardProductInfo(){
        try{
            List<ProductListingAdminDTO> productListingAdminDTO= adminInfoService.getDashboardProductInfo();
            return ResponseEntity.ok(productListingAdminDTO);
        } catch (Exception e) {
            throw new RuntimeException("Something went wrong!!");
        }
    }

//    flag-->> 1 for verification and other for removal
    @PostMapping("/approve-reject-item/{id}/{flag}")
    public ResponseEntity<?> approveRejectItem(@PathVariable Long id, @PathVariable Integer flag){
        try{
            itemService.approveRejectItems(id, flag);
            return ResponseHelper.getResponse(200, "Item Status Updated", null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    @GetMapping("/dashboard-orders")
    public ResponseEntity<?> getAllOrders() {
        try {
            return ResponseEntity.ok(adminInfoService.getAllOrders());
        } catch (Exception e) {
            return ResponseHelper.getResponseWithError(e);
        }
    }
    @GetMapping("/dashboard-users")
    public ResponseEntity<?> listAllTheUsers(){
        try{
            return ResponseEntity.ok(adminInfoService.listAllTheUsers());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
