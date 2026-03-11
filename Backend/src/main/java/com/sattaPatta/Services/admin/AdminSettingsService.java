package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminSettingsRequest;
import com.sattaPatta.DTO.Admin.AdminSettingsResponse;
import com.sattaPatta.DTO.Admin.HeroSetupResponse;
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

@Service
@RequiredArgsConstructor
public class AdminSettingsService {

    private final PlatformSettingsRepository settingsRepository;
    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";
    private static final String DEFAULT_HEADING_ONE = "Discover Something New";
    private static final String DEFAULT_SUB_HEADING_ONE = "Find quality picks from trusted local sellers.";
    private static final String DEFAULT_HEADING_TWO = "Sell With Confidence";
    private static final String DEFAULT_SUB_HEADING_TWO = "List your product in minutes and reach verified buyers.";

    @Transactional
    public AdminSettingsResponse getSettings() {
        PlatformSettings settings = loadOrCreate();
        return toResponse(settings);
    }

    @Transactional(readOnly = true)
    public HeroSetupResponse getHeroSetup() {
        PlatformSettings settings = loadOrCreate();
        return toHeroResponse(settings);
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
        PlatformSettings saved = settingsRepository.save(settings);
        return toResponse(saved);
    }

    @Transactional
    public HeroSetupResponse updateHeroSetup(
            String landingHeadingOne,
            String landingSubHeadingOne,
            String landingHeadingTwo,
            String landingSubHeadingTwo,
            MultipartFile imageOne,
            MultipartFile imageTwo
    ) {
        if (landingHeadingOne == null || landingHeadingOne.isBlank()) {
            throw new IllegalArgumentException("landingHeadingOne is required");
        }
        if (landingSubHeadingOne == null || landingSubHeadingOne.isBlank()) {
            throw new IllegalArgumentException("landingSubHeadingOne is required");
        }
        if (landingHeadingTwo == null || landingHeadingTwo.isBlank()) {
            throw new IllegalArgumentException("landingHeadingTwo is required");
        }
        if (landingSubHeadingTwo == null || landingSubHeadingTwo.isBlank()) {
            throw new IllegalArgumentException("landingSubHeadingTwo is required");
        }

        PlatformSettings settings = loadOrCreate();
        settings.setLandingHeadingOne(landingHeadingOne);
        settings.setLandingSubHeadingOne(landingSubHeadingOne);
        settings.setLandingHeadingTwo(landingHeadingTwo);
        settings.setLandingSubHeadingTwo(landingSubHeadingTwo);

        String newImageOne = storeImage(imageOne, "LandingImage1");
        String newImageTwo = storeImage(imageTwo, "LandingImage2");

        if (newImageOne != null) {
            deletePreviousIfDifferent(settings.getLandingImageOne(), newImageOne);
            settings.setLandingImageOne(newImageOne);
        }
        if (newImageTwo != null) {
            deletePreviousIfDifferent(settings.getLandingImageTwo(), newImageTwo);
            settings.setLandingImageTwo(newImageTwo);
        }

        PlatformSettings saved = settingsRepository.save(settings);
        return toHeroResponse(saved);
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
                .build();
    }

    private HeroSetupResponse toHeroResponse(PlatformSettings settings) {
        return HeroSetupResponse.builder()
                .landingImageOne(settings.getLandingImageOne())
                .landingImageTwo(settings.getLandingImageTwo())
                .landingHeadingOne(valueOrDefault(settings.getLandingHeadingOne(), DEFAULT_HEADING_ONE))
                .landingSubHeadingOne(valueOrDefault(settings.getLandingSubHeadingOne(), DEFAULT_SUB_HEADING_ONE))
                .landingHeadingTwo(valueOrDefault(settings.getLandingHeadingTwo(), DEFAULT_HEADING_TWO))
                .landingSubHeadingTwo(valueOrDefault(settings.getLandingSubHeadingTwo(), DEFAULT_SUB_HEADING_TWO))
                .build();
    }

    private String storeImage(MultipartFile file, String preferredBaseName) {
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

        String filename = preferredBaseName + extension;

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

    private void deletePreviousIfDifferent(String previousFileName, String newFileName) {
        if (previousFileName == null || previousFileName.isBlank() || previousFileName.equals(newFileName)) {
            return;
        }
        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.deleteIfExists(uploadPath.resolve(previousFileName));
        } catch (IOException ignored) {
            // keep update flow non-blocking if cleanup fails
        }
    }

    private String valueOrDefault(String value, String defaultValue) {
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

}
