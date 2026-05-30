package com.sattaPatta.Models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "platform_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlatformSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String platformName;
    private String supportEmail;
    private boolean maintenanceMode;

    private int tokenPrice;
    private int tokensPerListing;
    private int boostCost;

    private boolean enableEsewa;
    private boolean enableKhalti;
    private boolean enableBankTransfer;

    private String defaultTimezone;
    private int logRetentionDays;
    private boolean emailErrorAlerts;
    private String contactPhonePrimary;
    private String contactPhoneSecondary;
    private String contactAddress;
    private String facebookUrl;
    private String instagramUrl;
    private String tiktokUrl;

    @Column(name = "landing_image_one", columnDefinition = "TEXT")
    private String landingImageOne;

    @Column(name = "landing_image_two", columnDefinition = "TEXT")
    private String landingImageTwo;
    private String landingHeadingOne;
    private String landingSubHeadingOne;
    private String landingHeadingTwo;
    private String landingSubHeadingTwo;

    private String aboutStoryTitle;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aboutStoryParagraphOne;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aboutStoryParagraphTwo;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aboutStoryParagraphThree;
    @Column(name = "about_story_image", columnDefinition = "TEXT")
    private String aboutStoryImage;
    private String aboutMissionTitle;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aboutMissionParagraph;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String aboutMissionQuote;
    private String aboutMissionQuoteAuthor;
    @Column(name = "about_mission_image", columnDefinition = "TEXT")
    private String aboutMissionImage;
}
