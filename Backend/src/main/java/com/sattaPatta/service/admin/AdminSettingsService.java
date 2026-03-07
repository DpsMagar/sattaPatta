package com.sattaPatta.service.admin;

import com.sattaPatta.DTO.Admin.AdminSettingsRequest;
import com.sattaPatta.DTO.Admin.AdminSettingsResponse;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminSettingsService {

    private final PlatformSettingsRepository settingsRepository;
    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";
    private static final String DEFAULT_HEADING_ONE = "Discover Something New";
    private static final String DEFAULT_SUB_HEADING_ONE = "Find quality picks from trusted local sellers.";
    private static final String DEFAULT_HEADING_TWO = "Sell With Confidence";
    private static final String DEFAULT_SUB_HEADING_TWO = "List your product in minutes and reach verified buyers.";

    @Transactional(readOnly = true)
    public AdminSettingsResponse getSettings() {
        PlatformSettings settings = loadOrCreate();
        return toResponse(settings);
    }

    @Transactional
    public AdminSettingsResponse updateSettings(AdminSettingsRequest request) {
        PlatformSettings settings = loadOrCreate();

        settings.setPlatformName(request.getPlatformName());
        settings.setSupportEmail(request.getSupportEmail());
        settings.setMaintenanceMode(request.isMaintenanceMode());
        settings.setTokenPrice(request.getTokenPrice());
        settings.setTokensPerListing(request.getTokensPerListing());
        settings.setBoostCost(request.getBoostCost());
        settings.setEnableEsewa(request.isEnableEsewa());
        settings.setEnableKhalti(request.isEnableKhalti());
        settings.setEnableBankTransfer(request.isEnableBankTransfer());
        settings.setDefaultTimezone(request.getDefaultTimezone());
        settings.setLogRetentionDays(request.getLogRetentionDays());
        settings.setEmailErrorAlerts(request.isEmailErrorAlerts());
        settings.setLandingHeadingOne(request.getLandingHeadingOne());
        settings.setLandingSubHeadingOne(request.getLandingSubHeadingOne());
        settings.setLandingHeadingTwo(request.getLandingHeadingTwo());
        settings.setLandingSubHeadingTwo(request.getLandingSubHeadingTwo());

        PlatformSettings saved = settingsRepository.save(settings);
        return toResponse(saved);
    }

    @Transactional
    public AdminSettingsResponse updateLandingImages(MultipartFile imageOne, MultipartFile imageTwo) {
        PlatformSettings settings = loadOrCreate();

        String newImageOne = storeImage(imageOne);
        String newImageTwo = storeImage(imageTwo);

        if (newImageOne != null) {
            settings.setLandingImageOne(newImageOne);
        }
        if (newImageTwo != null) {
            settings.setLandingImageTwo(newImageTwo);
        }

        PlatformSettings saved = settingsRepository.save(settings);
        return toResponse(saved);
    }

    private PlatformSettings loadOrCreate() {
        return settingsRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> settingsRepository.save(defaultSettings()));
    }

    private PlatformSettings defaultSettings() {
        return PlatformSettings.builder()
                .platformName("SattaPatta")
                .supportEmail("support@sattapatta.com")
                .maintenanceMode(false)
                .tokenPrice(100)
                .tokensPerListing(1)
                .boostCost(2)
                .enableEsewa(true)
                .enableKhalti(true)
                .enableBankTransfer(true)
                .defaultTimezone("Asia/Kathmandu")
                .logRetentionDays(45)
                .emailErrorAlerts(true)
                .landingHeadingOne(DEFAULT_HEADING_ONE)
                .landingSubHeadingOne(DEFAULT_SUB_HEADING_ONE)
                .landingHeadingTwo(DEFAULT_HEADING_TWO)
                .landingSubHeadingTwo(DEFAULT_SUB_HEADING_TWO)
                .build();
    }

    private AdminSettingsResponse toResponse(PlatformSettings settings) {
        return AdminSettingsResponse.builder()
                .platformName(settings.getPlatformName())
                .supportEmail(settings.getSupportEmail())
                .maintenanceMode(settings.isMaintenanceMode())
                .tokenPrice(settings.getTokenPrice())
                .tokensPerListing(settings.getTokensPerListing())
                .boostCost(settings.getBoostCost())
                .enableEsewa(settings.isEnableEsewa())
                .enableKhalti(settings.isEnableKhalti())
                .enableBankTransfer(settings.isEnableBankTransfer())
                .defaultTimezone(settings.getDefaultTimezone())
                .logRetentionDays(settings.getLogRetentionDays())
                .emailErrorAlerts(settings.isEmailErrorAlerts())
                .landingImageOne(settings.getLandingImageOne())
                .landingImageTwo(settings.getLandingImageTwo())
                .landingHeadingOne(valueOrDefault(settings.getLandingHeadingOne(), DEFAULT_HEADING_ONE))
                .landingSubHeadingOne(valueOrDefault(settings.getLandingSubHeadingOne(), DEFAULT_SUB_HEADING_ONE))
                .landingHeadingTwo(valueOrDefault(settings.getLandingHeadingTwo(), DEFAULT_HEADING_TWO))
                .landingSubHeadingTwo(valueOrDefault(settings.getLandingSubHeadingTwo(), DEFAULT_SUB_HEADING_TWO))
                .build();
    }

    private String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
            throw new IllegalArgumentException("Only image uploads are allowed");
        }

        String originalName = file.getOriginalFilename();
        String extension = "";
        if (originalName != null && originalName.contains(".")) {
            extension = originalName.substring(originalName.lastIndexOf(".")).toLowerCase(Locale.ENGLISH);
        }

        String filename = UUID.randomUUID() + extension;

        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.createDirectories(uploadPath);
            Path target = uploadPath.resolve(filename);
            file.transferTo(target.toFile());
            return filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Unable to store image. Please try again.");
        }
    }

    private String valueOrDefault(String value, String defaultValue) {
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
