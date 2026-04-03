package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.AdminCreateProductRequest;
import com.sattaPatta.DTO.Admin.AdminOrderResponse;
import com.sattaPatta.DTO.Admin.AdminProductResponse;
import com.sattaPatta.DTO.Admin.AdminTokenReportResponse;
import com.sattaPatta.DTO.Admin.AdminUserResponse;
import com.sattaPatta.DTO.Admin.DashboardOverviewResponse;
import com.sattaPatta.DTO.Admin.OrderActionRequest;
import com.sattaPatta.DTO.Admin.ProductActionRequest;
import com.sattaPatta.DTO.Admin.UserStatusUpdateRequest;
import com.sattaPatta.Services.admin.AdminDashboardService;
import com.sattaPatta.Services.admin.AdminOrderService;
import com.sattaPatta.Services.admin.AdminProductService;
import com.sattaPatta.Services.admin.AdminTokenReportService;
import com.sattaPatta.Services.admin.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class DashboardController {

    private final AdminDashboardService dashboardService;
    private final AdminProductService productService;
    private final AdminOrderService orderService;
    private final AdminTokenReportService tokenReportService;
    private final AdminUserService userService;

    @GetMapping("/dashboard/overview")
    public DashboardOverviewResponse loadOverview() {
        return dashboardService.getOverview();
    }

    @GetMapping("/products")
    public List<AdminProductResponse> listProducts() {
        return productService.listProducts();
    }

    @PostMapping("/products")
    public ResponseEntity<AdminProductResponse> createProduct(@Valid @RequestBody AdminCreateProductRequest request) {
        return ResponseEntity.ok(productService.createProduct(request));
    }

    @PatchMapping("/products/{id}")
    public ResponseEntity<AdminProductResponse> moderateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductActionRequest request
    ) {
        return ResponseEntity.ok(productService.handleAction(id, request.getAction(), request.getNotes()));
    }

    @GetMapping("/orders")
    public List<AdminOrderResponse> listOrders() {
        return orderService.listOrders();
    }

    @GetMapping("/orders/cancellation-requests")
    public List<AdminOrderResponse> listCancellationRequests() {
        return orderService.listCancellationRequests();
    }

    @GetMapping("/orders/refund-processing")
    public List<AdminOrderResponse> listRefundProcessing() {
        return orderService.listRefundProcessing();
    }

    @GetMapping("/token-reports")
    public List<AdminTokenReportResponse> listTokenReports() {
        return tokenReportService.listTokenReports();
    }

    @PatchMapping("/orders/{id}")
    public ResponseEntity<AdminOrderResponse> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderActionRequest request
    ) {
        return ResponseEntity.ok(orderService.handleAction(id, request.getAction(), request.getNotes()));
    }

    @GetMapping("/users")
    public List<AdminUserResponse> listUsers() {
        return userService.listUsers();
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<AdminUserResponse> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(userService.updateStatus(id, request.getAction()));
    }
}
