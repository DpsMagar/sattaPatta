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
        String collectionImage = storeImage(request.getCollectionImageFile(), true);

        Donation donation = Donation.builder()
                .user(user)
                .collectionImage(collectionImage)
                .status("REQUESTED")
                .build();
        applyRequest(donation, request);

        return donationRepository.save(donation);
    }

    public List<Donation> getMyDonations() {
        return donationRepository.findByUserOrderByCreatedAtDesc(resolveCurrentUser());
    }

    public DonationRequest getEditableDonation(Long id) {
        Donation donation = getOwnedDonation(id);
        ensureEditable(donation);

        DonationRequest request = new DonationRequest();
        request.setItemCount(donation.getItemCount());
        request.setItemDescription(donation.getItemDescription());
        request.setNeedsWashing(donation.getNeedsWashing());
        request.setHasShoesOrAccessories(Boolean.TRUE.equals(donation.getHasShoesOrAccessories()));
        request.setContactName(donation.getContactName());
        request.setContactPhone(donation.getContactPhone());
        request.setPickupAddress(donation.getPickupAddress());
        request.setPickupCity(donation.getPickupCity());
        request.setPickupArea(donation.getPickupArea());
        request.setPickupLandmark(donation.getPickupLandmark());
        request.setPreferredPickupDate(donation.getPreferredPickupDate());
        request.setPreferredPickupWindow(donation.getPreferredPickupWindow());
        request.setDonationNotes(donation.getDonationNotes());
        return request;
    }

    public Donation updateDonation(Long id, DonationRequest request) {
        Donation donation = getOwnedDonation(id);
        ensureEditable(donation);

        MultipartFile collectionImageFile = request.getCollectionImageFile();
        if (collectionImageFile != null && !collectionImageFile.isEmpty()) {
            donation.setCollectionImage(storeImage(collectionImageFile, false));
        }

        applyRequest(donation, request);
        return donationRepository.save(donation);
    }

    private int estimateReward(Integer itemCount) {
        if (itemCount == null || itemCount <= 0) {
            return 0;
        }
        return Math.min(itemCount * 5, 100);
    }

    private void applyRequest(Donation donation, DonationRequest request) {
        donation.setItemCount(request.getItemCount());
        donation.setItemDescription(request.getItemDescription());
        donation.setNeedsWashing(request.getNeedsWashing());
        donation.setHasShoesOrAccessories(Boolean.TRUE.equals(request.getHasShoesOrAccessories()));
        donation.setContactName(request.getContactName());
        donation.setContactPhone(request.getContactPhone());
        donation.setPickupAddress(request.getPickupAddress());
        donation.setPickupCity(request.getPickupCity());
        donation.setPickupArea(request.getPickupArea());
        donation.setPickupLandmark(request.getPickupLandmark());
        donation.setPreferredPickupDate(request.getPreferredPickupDate());
        donation.setPreferredPickupWindow(request.getPreferredPickupWindow());
        donation.setDonationNotes(request.getDonationNotes());
        donation.setReward(estimateReward(request.getItemCount()));
    }

    private Donation getOwnedDonation(Long id) {
        User user = resolveCurrentUser();
        return donationRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Donation request not found"));
    }

    private void ensureEditable(Donation donation) {
        if (!"REQUESTED".equals(resolveStatus(donation.getStatus()))) {
            throw new IllegalStateException("Only requested donations can be edited");
        }
    }

    private User resolveCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new IllegalStateException("You need to be logged in to donate items");
        }

        return userRepository.findByPhone(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Your account could not be found"));
    }

    private String storeImage(MultipartFile file, boolean required) {
        if (file == null || file.isEmpty()) {
            if (!required) {
                return null;
            }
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

    private String resolveStatus(String status) {
        if (status == null || status.isBlank() || "PENDING".equalsIgnoreCase(status)) {
            return "REQUESTED";
        }
        return status.trim().toUpperCase(Locale.ROOT);
    }
}
