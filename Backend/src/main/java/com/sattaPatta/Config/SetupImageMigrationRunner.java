package com.sattaPatta.Config;

import com.sattaPatta.Models.BlogPost;
import com.sattaPatta.Models.Donation;
import com.sattaPatta.Models.PlatformSettings;
import com.sattaPatta.Models.PromoCode;
import com.sattaPatta.Repositories.BlogPostRepository;
import com.sattaPatta.Repositories.DonationRepository;
import com.sattaPatta.Repositories.PlatformSettingsRepository;
import com.sattaPatta.Repositories.PromoCodeRepository;
import com.sattaPatta.Services.ImageStorageService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Slf4j
@Component
@RequiredArgsConstructor
public class SetupImageMigrationRunner implements CommandLineRunner {

    private final PlatformSettingsRepository settingsRepository;
    private final BlogPostRepository blogPostRepository;
    private final PromoCodeRepository promoCodeRepository;
    private final DonationRepository donationRepository;
    private final EntityManager entityManager;
    private final ImageStorageService imageStorageService;

    @Override
    @Transactional
    public void run(String... args) {
        try {
            migratePlatformSettings();
            migrateHeroSetupTwo();
            migrateBlogImages();
            migratePromoImages();
            migrateDonationImages();
        } catch (RuntimeException ex) {
            log.warn("MinIO image migration did not complete: {}", ex.getMessage());
        }
    }

    private void migratePlatformSettings() {
        settingsRepository.findTopByOrderByIdAsc().ifPresent(settings -> {
            settings.setLandingImageOne(migrateImage(
                    settings.getLandingImageOne(),
                    "setup/hero/landing-image-one" + extension(settings.getLandingImageOne(), ".jpg"),
                    "/images/slide-01.jpg"
            ));
            settings.setLandingImageTwo(migrateImage(
                    settings.getLandingImageTwo(),
                    "setup/hero/landing-image-two" + extension(settings.getLandingImageTwo(), ".jpg"),
                    "/images/slide-02.jpg"
            ));
            settings.setAboutStoryImage(migrateImage(
                    settings.getAboutStoryImage(),
                    "setup/about/story" + extension(settings.getAboutStoryImage(), ".jpg"),
                    "/images/about-01.jpg"
            ));
            settings.setAboutMissionImage(migrateImage(
                    settings.getAboutMissionImage(),
                    "setup/about/mission" + extension(settings.getAboutMissionImage(), ".jpg"),
                    "/images/about-02.jpg"
            ));
            settingsRepository.save(settings);
        });
    }

    private void migrateHeroSetupTwo() {
        List<?> rows = entityManager.createNativeQuery("""
                SELECT id, display_order, image
                FROM hero_setup_two_item
                """).getResultList();

        for (Object row : rows) {
            Object[] values = (Object[]) row;
            Long id = ((Number) values[0]).longValue();
            Integer displayOrder = ((Number) values[1]).intValue();
            String image = values[2] == null ? null : values[2].toString();
            String target = "setup/banners/banner-" + displayOrder + extension(image, ".jpg");
            String migrated = migrateImage(image, target, defaultBanner(displayOrder));
            if (!equalsNullable(image, migrated)) {
                entityManager.createNativeQuery("UPDATE hero_setup_two_item SET image = :image WHERE id = :id")
                        .setParameter("image", migrated)
                        .setParameter("id", id)
                        .executeUpdate();
            }
        }
    }

    private void migrateBlogImages() {
        for (BlogPost post : blogPostRepository.findAll()) {
            String target = "blog/posts/" + post.getId() + "/image" + extension(post.getImage(), ".jpg");
            String migrated = migrateImage(post.getImage(), target, "/images/blog-04.jpg");
            if (!equalsNullable(post.getImage(), migrated)) {
                post.setImage(migrated);
                blogPostRepository.save(post);
            }
        }
    }

    private void migratePromoImages() {
        for (PromoCode promoCode : promoCodeRepository.findAll()) {
            String image = promoCode.getImage();
            if (image == null || image.isBlank()) {
                continue;
            }
            String safeCode = promoCode.getCode() == null ? "promo-" + promoCode.getId() : promoCode.getCode().replaceAll("[^A-Za-z0-9_-]", "");
            String target = "promo-codes/" + safeCode + "/image" + extension(image, ".jpg");
            String migrated = migrateImage(image, target, null);
            if (!equalsNullable(image, migrated)) {
                promoCode.setImage(migrated);
                promoCodeRepository.save(promoCode);
            }
        }
    }

    private void migrateDonationImages() {
        for (Donation donation : donationRepository.findAll()) {
            String image = donation.getCollectionImage();
            if (image == null || image.isBlank()) {
                continue;
            }
            String target = "donations/collections/" + donation.getId() + extension(image, ".jpg");
            String migrated = migrateImage(image, target, null);
            if (!equalsNullable(image, migrated)) {
                donation.setCollectionImage(migrated);
                donationRepository.save(donation);
            }
        }
    }

    private String migrateImage(String image, String target, String fallbackStaticPath) {
        if (imageStorageService.isManagedObjectKey(image)) {
            return image;
        }
        if (image != null && !image.isBlank() && !image.startsWith("/images/") && !image.startsWith("http")) {
            return imageStorageService.migrateUploadedFileName(image, target);
        }
        return imageStorageService.migrateImageReference(image, target, fallbackStaticPath);
    }

    private String defaultBanner(Integer displayOrder) {
        if (displayOrder != null && displayOrder == 2) {
            return "/images/banner-02.jpg";
        }
        if (displayOrder != null && displayOrder == 3) {
            return "/images/banner-03.jpg";
        }
        return "/images/banner-01.jpg";
    }

    private String extension(String image, String fallback) {
        if (image == null || image.isBlank()) {
            return fallback;
        }
        int queryIndex = image.indexOf('?');
        String clean = queryIndex >= 0 ? image.substring(0, queryIndex) : image;
        int dotIndex = clean.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == clean.length() - 1) {
            return fallback;
        }
        String extension = clean.substring(dotIndex).toLowerCase(Locale.ENGLISH);
        return extension.length() > 8 ? fallback : extension;
    }

    private boolean equalsNullable(String left, String right) {
        if (left == null) {
            return right == null;
        }
        return left.equals(right);
    }
}
