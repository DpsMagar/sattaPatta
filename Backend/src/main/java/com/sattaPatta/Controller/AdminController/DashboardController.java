package com.sattaPatta.Controller.AdminController;

import com.sattaPatta.DTO.Admin.AdminCreateProductRequest;
import com.sattaPatta.DTO.Admin.AdminCreatePromoCodeRequest;
import com.sattaPatta.DTO.Admin.AdminDonationActionRequest;
import com.sattaPatta.DTO.Admin.AdminDonationReportResponse;
import com.sattaPatta.DTO.Admin.AdminDonationResponse;
import com.sattaPatta.DTO.Admin.AdminDonationUpdateRequest;
import com.sattaPatta.DTO.Admin.AdminOrderResponse;
import com.sattaPatta.DTO.Admin.AdminProductResponse;
import com.sattaPatta.DTO.Admin.AdminPromoCodeResponse;
import com.sattaPatta.DTO.Admin.AdminPromoReportResponse;
import com.sattaPatta.DTO.Admin.AdminRecycleActionRequest;
import com.sattaPatta.DTO.Admin.AdminRecycleReportResponse;
import com.sattaPatta.DTO.Admin.AdminRecycleResponse;
import com.sattaPatta.DTO.Admin.AdminRecycleUpdateRequest;
import com.sattaPatta.DTO.Admin.AdminTokenReportResponse;
import com.sattaPatta.DTO.Admin.AdminUserResponse;
import com.sattaPatta.DTO.Admin.DashboardOverviewResponse;
import com.sattaPatta.DTO.Admin.OrderActionRequest;
import com.sattaPatta.DTO.Admin.PromoCodeStatusUpdateRequest;
import com.sattaPatta.DTO.Admin.ProductActionRequest;
import com.sattaPatta.DTO.Admin.UserStatusUpdateRequest;
import com.sattaPatta.Services.admin.AdminDashboardService;
import com.sattaPatta.Services.admin.AdminDonationService;
import com.sattaPatta.Services.admin.AdminOrderService;
import com.sattaPatta.Services.admin.AdminProductService;
import com.sattaPatta.Services.admin.AdminPromoCodeService;
import com.sattaPatta.Services.admin.AdminRecycleService;
import com.sattaPatta.Services.admin.AdminTokenReportService;
import com.sattaPatta.Services.admin.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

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
    private final AdminDonationService donationService;
    private final AdminRecycleService recycleService;
    private final AdminPromoCodeService promoCodeService;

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

    @PostMapping("/products/{id}")
    public ResponseEntity<AdminProductResponse> moderateProductPost(
            @PathVariable Long id,
            @Valid @RequestBody ProductActionRequest request
    ) {
        return moderateProduct(id, request);
    }

    @GetMapping("/promocodes")
    public List<AdminPromoCodeResponse> listPromoCodes() {
        return promoCodeService.listPromoCodes();
    }

    @PostMapping("/promocodes")
    public ResponseEntity<AdminPromoCodeResponse> createPromoCode(@Valid @ModelAttribute AdminCreatePromoCodeRequest request) {
        return ResponseEntity.ok(promoCodeService.createPromoCode(request));
    }

    @PutMapping("/promocodes/{id}")
    public ResponseEntity<AdminPromoCodeResponse> updatePromoCode(
            @PathVariable Long id,
            @Valid @ModelAttribute AdminCreatePromoCodeRequest request
    ) {
        return ResponseEntity.ok(promoCodeService.updatePromoCode(id, request));
    }

    @PatchMapping("/promocodes/{id}")
    public ResponseEntity<AdminPromoCodeResponse> updatePromoCodeStatus(
            @PathVariable Long id,
            @Valid @RequestBody PromoCodeStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(promoCodeService.updateStatus(id, request.getActive()));
    }

    @GetMapping("/promocodes/report")
    public AdminPromoReportResponse promoCodeReport() {
        return promoCodeService.getReport();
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

    @GetMapping("/donations")
    public List<AdminDonationResponse> listDonations(
            @RequestParam(value = "status", required = false) String status
    ) {
        return donationService.listDonations(status);
    }

    @GetMapping("/donations/report")
    public AdminDonationReportResponse donationReport() {
        return donationService.buildReport();
    }

    @PatchMapping("/donations/{id}")
    public ResponseEntity<AdminDonationResponse> updateDonation(
            @PathVariable Long id,
            @Valid @RequestBody AdminDonationUpdateRequest request
    ) {
        return ResponseEntity.ok(donationService.updateDonation(id, request));
    }

    @PostMapping("/donations/{id}/actions")
    public ResponseEntity<AdminDonationResponse> actionDonation(
            @PathVariable Long id,
            @Valid @RequestBody AdminDonationActionRequest request
    ) {
        return ResponseEntity.ok(donationService.applyAction(id, request.getAction()));
    }

    @GetMapping("/recycling")
    public List<AdminRecycleResponse> listRecycling(
            @RequestParam(value = "status", required = false) String status
    ) {
        return recycleService.listRecycling(status);
    }

    @GetMapping("/recycling/report")
    public AdminRecycleReportResponse recyclingReport() {
        return recycleService.buildReport();
    }

    @PatchMapping("/recycling/{id}")
    public ResponseEntity<AdminRecycleResponse> updateRecycling(
            @PathVariable Long id,
            @Valid @RequestBody AdminRecycleUpdateRequest request
    ) {
        return ResponseEntity.ok(recycleService.updateRecycling(id, request));
    }

    @PostMapping("/recycling/{id}/actions")
    public ResponseEntity<AdminRecycleResponse> actionRecycling(
            @PathVariable Long id,
            @Valid @RequestBody AdminRecycleActionRequest request
    ) {
        return ResponseEntity.ok(recycleService.applyAction(id, request.getAction()));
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
