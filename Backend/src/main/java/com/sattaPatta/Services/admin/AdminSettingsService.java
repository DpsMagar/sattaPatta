package com.sattaPatta.Services.admin;

import com.sattaPatta.DTO.Admin.AdminSettingsRequest;
import com.sattaPatta.DTO.Admin.AdminSettingsResponse;
import com.sattaPatta.DTO.Admin.AboutSetupResponse;
import com.sattaPatta.DTO.Admin.AboutSetupRequest;
import com.sattaPatta.DTO.Admin.HeroSetupResponse;
import com.sattaPatta.DTO.Admin.HeroSetupRequest;
import com.sattaPatta.DTO.Admin.HeroSetupTwoItemRequest;
import com.sattaPatta.DTO.Admin.HeroSetupTwoItemResponse;
import com.sattaPatta.DTO.Admin.HeroSetupTwoRequest;
import com.sattaPatta.DTO.Admin.HeroSetupTwoResponse;
import com.sattaPatta.Models.HeroSetupTwoItem;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminSettingsService {

    private final PlatformSettingsRepository settingsRepository;
    private final EntityManager entityManager;
    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";
    private static final String DEFAULT_LANDING_IMAGE_ONE = "/images/slide-01.jpg";
    private static final String DEFAULT_LANDING_IMAGE_TWO = "/images/slide-02.jpg";
    private static final String DEFAULT_HEADING_ONE = "NEW SEASON";
    private static final String DEFAULT_SUB_HEADING_ONE = "Women Collection 2018";
    private static final String DEFAULT_HEADING_TWO = "Jackets & Coats";
    private static final String DEFAULT_SUB_HEADING_TWO = "Men New-Season";
    private static final String DEFAULT_ABOUT_STORY_TITLE = "Our Story";
    private static final String DEFAULT_ABOUT_STORY_PARAGRAPH_ONE = "SattaPatta is built for local discovery, trusted resale, and cleaner everyday commerce. We want buyers to find worthwhile products faster and sellers to present them with confidence.";
    private static final String DEFAULT_ABOUT_STORY_PARAGRAPH_TWO = "The platform focuses on practical listings, approachable design, and a marketplace experience that feels local instead of anonymous. Better structure leads to better buying decisions.";
    private static final String DEFAULT_ABOUT_STORY_PARAGRAPH_THREE = "Questions, partnerships, or support requests can always be routed through the marketplace contact channels so customers and sellers know exactly where to reach us.";
    private static final String DEFAULT_ABOUT_MISSION_TITLE = "Our Mission";
    private static final String DEFAULT_ABOUT_MISSION_PARAGRAPH = "Our mission is to make second-hand and local marketplace transactions feel credible, efficient, and worth returning to. That means better presentation tools for sellers and sharper filtering for buyers.";
    private static final String DEFAULT_ABOUT_MISSION_QUOTE = "Good marketplaces reduce friction, build trust, and let quality listings speak clearly.";
    private static final String DEFAULT_ABOUT_MISSION_QUOTE_AUTHOR = "SattaPatta Team";
    private static final List<HeroSetupTwoItem> DEFAULT_HERO_SETUP_TWO_ITEMS = List.of(
            HeroSetupTwoItem.builder().displayOrder(1).header("Women").subHeader("Spring 2018").image("/images/banner-01.jpg").build(),
            HeroSetupTwoItem.builder().displayOrder(2).header("Men").subHeader("Spring 2018").image("/images/banner-02.jpg").build(),
            HeroSetupTwoItem.builder().displayOrder(3).header("Accessories").subHeader("New Trend").image("/images/banner-03.jpg").build()
    );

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

    @Transactional(readOnly = true)
    public AboutSetupResponse getAboutSetup() {
        PlatformSettings settings = loadOrCreate();
        return toAboutResponse(settings);
    }

    @Transactional
    public HeroSetupTwoResponse getHeroSetupTwo() {
        ensureHeroSetupTwoDefaults();
        return HeroSetupTwoResponse.builder()
                .items(loadHeroSetupTwoItems())
                .build();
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
        settings.setContactPhonePrimary(request.getContactPhonePrimary());
        settings.setContactPhoneSecondary(request.getContactPhoneSecondary());
        settings.setContactAddress(request.getContactAddress());
        settings.setFacebookUrl(request.getFacebookUrl());
        settings.setInstagramUrl(request.getInstagramUrl());
        settings.setTiktokUrl(request.getTiktokUrl());
        PlatformSettings saved = settingsRepository.save(settings);
        return toResponse(saved);
    }

    @Transactional
    public HeroSetupResponse updateHeroSetup(HeroSetupRequest request) {
        PlatformSettings settings = loadOrCreate();
        settings.setLandingHeadingOne(request.getLandingHeadingOne());
        settings.setLandingSubHeadingOne(request.getLandingSubHeadingOne());
        settings.setLandingHeadingTwo(request.getLandingHeadingTwo());
        settings.setLandingSubHeadingTwo(request.getLandingSubHeadingTwo());

        String newImageOne = storeImage(request.getLandingImageOne(), "LandingImage1");
        String newImageTwo = storeImage(request.getLandingImageTwo(), "LandingImage2");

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

    @Transactional
    public AboutSetupResponse updateAboutSetup(AboutSetupRequest request) {
        PlatformSettings settings = loadOrCreate();
        settings.setAboutStoryTitle(request.getStoryTitle());
        settings.setAboutStoryParagraphOne(request.getStoryParagraphOne());
        settings.setAboutStoryParagraphTwo(request.getStoryParagraphTwo());
        settings.setAboutStoryParagraphThree(request.getStoryParagraphThree());
        settings.setAboutMissionTitle(request.getMissionTitle());
        settings.setAboutMissionParagraph(request.getMissionParagraph());
        settings.setAboutMissionQuote(request.getMissionQuote());
        settings.setAboutMissionQuoteAuthor(request.getMissionQuoteAuthor());

        String newStoryImage = storeImage(request.getStoryImage(), "AboutStoryImage");
        String newMissionImage = storeImage(request.getMissionImage(), "AboutMissionImage");

        if (newStoryImage != null) {
            deletePreviousIfDifferent(settings.getAboutStoryImage(), newStoryImage);
            settings.setAboutStoryImage(newStoryImage);
        }
        if (newMissionImage != null) {
            deletePreviousIfDifferent(settings.getAboutMissionImage(), newMissionImage);
            settings.setAboutMissionImage(newMissionImage);
        }

        PlatformSettings saved = settingsRepository.save(settings);
        return toAboutResponse(saved);
    }

    @Transactional
    public HeroSetupTwoResponse updateHeroSetupTwo(
            HeroSetupTwoRequest request,
            MultipartFile imageOne,
            MultipartFile imageTwo,
            MultipartFile imageThree
    ) {
        ensureHeroSetupTwoDefaults();
        List<MultipartFile> images = Arrays.asList(imageOne, imageTwo, imageThree);

        for (HeroSetupTwoItemRequest item : request.getItems()) {
            String newImage = null;
            int imageIndex = item.getDisplayOrder() - 1;
            if (imageIndex >= 0 && imageIndex < images.size()) {
                newImage = storeImage(images.get(imageIndex), "HeroSetup2_" + item.getDisplayOrder());
            }

            if (newImage == null) {
                entityManager.createNativeQuery("""
                        UPDATE hero_setup_two_item
                        SET display_order = :displayOrder,
                            header = :header,
                            sub_header = :subHeader
                        WHERE id = :id
                        """)
                        .setParameter("displayOrder", item.getDisplayOrder())
                        .setParameter("header", item.getHeader())
                        .setParameter("subHeader", item.getSubHeader())
                        .setParameter("id", item.getId())
                        .executeUpdate();
            } else {
                String previousImage = loadHeroSetupTwoStoredImage(item.getId());
                entityManager.createNativeQuery("""
                        UPDATE hero_setup_two_item
                        SET display_order = :displayOrder,
                            header = :header,
                            sub_header = :subHeader,
                            image = :image
                        WHERE id = :id
                        """)
                        .setParameter("displayOrder", item.getDisplayOrder())
                        .setParameter("header", item.getHeader())
                        .setParameter("subHeader", item.getSubHeader())
                        .setParameter("image", newImage)
                        .setParameter("id", item.getId())
                        .executeUpdate();
                deletePreviousIfDifferent(previousImage, newImage);
            }
        }

        return HeroSetupTwoResponse.builder()
                .items(loadHeroSetupTwoItems())
                .build();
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
                .contactPhonePrimary("+977 98XXXXXXXX")
                .contactPhoneSecondary("")
                .contactAddress("Kathmandu, Nepal")
                .facebookUrl("")
                .instagramUrl("")
                .tiktokUrl("")
                .landingHeadingOne(DEFAULT_HEADING_ONE)
                .landingSubHeadingOne(DEFAULT_SUB_HEADING_ONE)
                .landingHeadingTwo(DEFAULT_HEADING_TWO)
                .landingSubHeadingTwo(DEFAULT_SUB_HEADING_TWO)
                .aboutStoryTitle(DEFAULT_ABOUT_STORY_TITLE)
                .aboutStoryParagraphOne(DEFAULT_ABOUT_STORY_PARAGRAPH_ONE)
                .aboutStoryParagraphTwo(DEFAULT_ABOUT_STORY_PARAGRAPH_TWO)
                .aboutStoryParagraphThree(DEFAULT_ABOUT_STORY_PARAGRAPH_THREE)
                .aboutMissionTitle(DEFAULT_ABOUT_MISSION_TITLE)
                .aboutMissionParagraph(DEFAULT_ABOUT_MISSION_PARAGRAPH)
                .aboutMissionQuote(DEFAULT_ABOUT_MISSION_QUOTE)
                .aboutMissionQuoteAuthor(DEFAULT_ABOUT_MISSION_QUOTE_AUTHOR)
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
                .contactPhonePrimary(settings.getContactPhonePrimary())
                .contactPhoneSecondary(settings.getContactPhoneSecondary())
                .contactAddress(settings.getContactAddress())
                .facebookUrl(settings.getFacebookUrl())
                .instagramUrl(settings.getInstagramUrl())
                .tiktokUrl(settings.getTiktokUrl())
                .build();
    }

    private HeroSetupResponse toHeroResponse(PlatformSettings settings) {
        return HeroSetupResponse.builder()
                .landingImageOne(resolvePublicImage(settings.getLandingImageOne(), DEFAULT_LANDING_IMAGE_ONE))
                .landingImageTwo(resolvePublicImage(settings.getLandingImageTwo(), DEFAULT_LANDING_IMAGE_TWO))
                .landingHeadingOne(valueOrDefault(settings.getLandingHeadingOne(), DEFAULT_HEADING_ONE))
                .landingSubHeadingOne(valueOrDefault(settings.getLandingSubHeadingOne(), DEFAULT_SUB_HEADING_ONE))
                .landingHeadingTwo(valueOrDefault(settings.getLandingHeadingTwo(), DEFAULT_HEADING_TWO))
                .landingSubHeadingTwo(valueOrDefault(settings.getLandingSubHeadingTwo(), DEFAULT_SUB_HEADING_TWO))
                .build();
    }

    private AboutSetupResponse toAboutResponse(PlatformSettings settings) {
        return AboutSetupResponse.builder()
                .storyTitle(valueOrDefault(settings.getAboutStoryTitle(), DEFAULT_ABOUT_STORY_TITLE))
                .storyParagraphOne(valueOrDefault(settings.getAboutStoryParagraphOne(), DEFAULT_ABOUT_STORY_PARAGRAPH_ONE))
                .storyParagraphTwo(valueOrDefault(settings.getAboutStoryParagraphTwo(), DEFAULT_ABOUT_STORY_PARAGRAPH_TWO))
                .storyParagraphThree(valueOrDefault(settings.getAboutStoryParagraphThree(), DEFAULT_ABOUT_STORY_PARAGRAPH_THREE))
                .storyImage(resolvePublicImage(settings.getAboutStoryImage(), "/images/about-01.jpg"))
                .missionTitle(valueOrDefault(settings.getAboutMissionTitle(), DEFAULT_ABOUT_MISSION_TITLE))
                .missionParagraph(valueOrDefault(settings.getAboutMissionParagraph(), DEFAULT_ABOUT_MISSION_PARAGRAPH))
                .missionQuote(valueOrDefault(settings.getAboutMissionQuote(), DEFAULT_ABOUT_MISSION_QUOTE))
                .missionQuoteAuthor(valueOrDefault(settings.getAboutMissionQuoteAuthor(), DEFAULT_ABOUT_MISSION_QUOTE_AUTHOR))
                .missionImage(resolvePublicImage(settings.getAboutMissionImage(), "/images/about-02.jpg"))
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
        if (previousFileName.startsWith("/images/") || previousFileName.startsWith("http://") || previousFileName.startsWith("https://")) {
            return;
        }
        try {
            Path uploadPath = Paths.get(System.getProperty("user.dir"), UPLOAD_DIR);
            Files.deleteIfExists(uploadPath.resolve(previousFileName));
        } catch (IOException ignored) {
            // keep update flow non-blocking if cleanup fails
        }
    }

    private String resolvePublicImage(String image, String fallback) {
        if (image == null || image.isBlank()) {
            return fallback;
        }
        if (image.startsWith("/images/") || image.startsWith("http://") || image.startsWith("https://")) {
            return image;
        }
        return "/images/uploads/" + image;
    }

    private String valueOrDefault(String value, String defaultValue) {
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private void ensureHeroSetupTwoDefaults() {
        Number count = (Number) entityManager.createNativeQuery("SELECT COUNT(*) FROM hero_setup_two_item").getSingleResult();
        if (count != null && count.longValue() > 0) {
            return;
        }

        for (HeroSetupTwoItem item : DEFAULT_HERO_SETUP_TWO_ITEMS) {
            entityManager.createNativeQuery("""
                    INSERT INTO hero_setup_two_item (display_order, header, sub_header, image)
                    VALUES (:displayOrder, :header, :subHeader, :image)
                    """)
                    .setParameter("displayOrder", item.getDisplayOrder())
                    .setParameter("header", item.getHeader())
                    .setParameter("subHeader", item.getSubHeader())
                    .setParameter("image", item.getImage())
                    .executeUpdate();
        }
    }

    @SuppressWarnings("unchecked")
    private List<HeroSetupTwoItemResponse> loadHeroSetupTwoItems() {
        return entityManager.createNamedQuery("HeroSetupTwoItem.loadAll", HeroSetupTwoItemResponse.class)
                .getResultList();
    }

    private String loadHeroSetupTwoStoredImage(Long id) {
        Object result = entityManager.createNativeQuery("""
                SELECT image
                FROM hero_setup_two_item
                WHERE id = :id
                """)
                .setParameter("id", id)
                .getSingleResult();
        return result == null ? null : result.toString();
    }

}
