package com.sattaPatta.Services;

import com.sattaPatta.DTO.Donation.DonationRequest;
import com.sattaPatta.Models.Donation;
import com.sattaPatta.Models.User;
import com.sattaPatta.Repositories.DonationRepository;
import com.sattaPatta.Repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DonationService {

    private static final String UPLOAD_DIR = "src/main/resources/static/images/uploads";

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;

    public Donation createDonation(DonationRequest request) {
        User user = resolveCurrentUser();
        String collectionImage = storeImage(request.getCollectionImageFile());

        Donation donation = Donation.builder()
                .user(user)
                .itemCount(request.getItemCount())
                .itemDescription(request.getItemDescription())
                .needsWashing(request.getNeedsWashing())
                .hasShoesOrAccessories(Boolean.TRUE.equals(request.getHasShoesOrAccessories()))
                .collectionImage(collectionImage)
                .contactName(request.getContactName())
                .contactPhone(request.getContactPhone())
                .pickupAddress(request.getPickupAddress())
                .pickupCity(request.getPickupCity())
                .pickupArea(request.getPickupArea())
                .pickupLandmark(request.getPickupLandmark())
                .preferredPickupDate(request.getPreferredPickupDate())
                .preferredPickupWindow(request.getPreferredPickupWindow())
                .donationNotes(request.getDonationNotes())
                .status("REQUESTED")
                .reward(estimateReward(request.getItemCount()))
                .build();

        return donationRepository.save(donation);
    }

    public List<Donation> getMyDonations() {
        return donationRepository.findByUserOrderByCreatedAtDesc(resolveCurrentUser());
    }

    private int estimateReward(Integer itemCount) {
        if (itemCount == null || itemCount <= 0) {
            return 0;
        }
        return Math.min(itemCount * 5, 100);
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You need to be logged in to donate items");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Your account could not be found"));
    }

    private String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalStateException("Collection image is required");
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
}
