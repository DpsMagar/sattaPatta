package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Admin.BlogPostItemResponse;
import com.sattaPatta.DTO.Admin.AboutSetupResponse;
import com.sattaPatta.DTO.Admin.HeroSetupResponse;
import com.sattaPatta.DTO.Admin.HeroSetupTwoResponse;
import com.sattaPatta.DTO.Contact.ContactMessageRequest;
import com.sattaPatta.DTO.Customer.CollectionItemDto;
import com.sattaPatta.DTO.Customer.CollectionSummaryDto;
import com.sattaPatta.DTO.Customer.CartCheckoutRequest;
import com.sattaPatta.DTO.Customer.PromoDetailDto;
import com.sattaPatta.DTO.Customer.PromoPublicCardDto;
import com.sattaPatta.DTO.Customer.PromoCollectionSummaryDto;
import com.sattaPatta.DTO.Donation.DonationRequest;
import com.sattaPatta.DTO.Item.AddItemRequest;
import com.sattaPatta.DTO.Item.StorefrontQuickViewDto;
import com.sattaPatta.Enums.ItemCategory;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Models.CollectionView;
import com.sattaPatta.Models.ProductView;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Repositories.UserRepository;
import com.sattaPatta.Services.CustomerCollectionService;
import com.sattaPatta.Services.BlogPostService;
import com.sattaPatta.Services.ContactMailService;
import com.sattaPatta.Services.CustomerItemService;
import com.sattaPatta.Services.CustomerPromoCodeService;
import com.sattaPatta.Services.DonationService;
import com.sattaPatta.Services.ImageStorageService;
import com.sattaPatta.Services.admin.AdminSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private static final int PRODUCT_PAGE_SIZE = 8;
    private static final int HOME_PRODUCT_PAGE_SIZE = 16;
    private static final int MAX_PRODUCT_PAGE_SIZE = 32;

    private final CustomerItemService customerItemService;
    private final CustomerCollectionService customerCollectionService;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final BlogPostService blogPostService;
    private final AdminSettingsService settingsService;
    private final DonationService donationService;
    private final CustomerPromoCodeService customerPromoCodeService;
    private final ContactMailService contactMailService;
    private final ImageStorageService imageStorageService;

    @GetMapping("/")
    public String home(Model model) {
        HeroSetupResponse heroSetup = settingsService.getHeroSetup();
        HeroSetupTwoResponse heroSetupTwo = settingsService.getHeroSetupTwo();
        model.addAttribute("title", "Featured Products");
        model.addAttribute("description", "Handpicked favorites");
        ProductPage productPage = loadProductPage("all", 0, HOME_PRODUCT_PAGE_SIZE);
        model.addAttribute("products", productPage.products());
        model.addAttribute("productLimit", HOME_PRODUCT_PAGE_SIZE);
        model.addAttribute("hasMoreProducts", productPage.hasMore());
        model.addAttribute("productTotal", productPage.total());
        model.addAttribute("heroSlides", List.of(
                new HeroSlide(heroSetup.getLandingImageOne(), heroSetup.getLandingSubHeadingOne(), heroSetup.getLandingHeadingOne()),
                new HeroSlide(heroSetup.getLandingImageTwo(), heroSetup.getLandingSubHeadingTwo(), heroSetup.getLandingHeadingTwo())
        ));
        model.addAttribute("heroSetupTwoItems", heroSetupTwo.getItems());
        model.addAttribute("discoveryEntries", buildDiscoveryEntries());

        return "index";
    }

    @GetMapping({"/index.html"})
    public String indexAlias() {
        return "redirect:/";
    }

    @GetMapping({"/product", "/product.html"})
    public String product(
            @RequestParam(value = "collection", required = false) String collection,
            Model model
    ) {
        String normalizedCollection = normalizeCollection(collection);
        ProductPage productPage = loadProductPage(normalizedCollection, 0, PRODUCT_PAGE_SIZE);
        model.addAttribute("products", productPage.products());
        model.addAttribute("selectedCollection", normalizedCollection);
        model.addAttribute("productLimit", PRODUCT_PAGE_SIZE);
        model.addAttribute("hasMoreProducts", productPage.hasMore());
        model.addAttribute("productTotal", productPage.total());
        return "product";
    }

    @ResponseBody
    @GetMapping("/api/products")
    public ProductPage productsPage(
            @RequestParam(value = "collection", required = false) String collection,
            @RequestParam(value = "offset", defaultValue = "0") int offset,
            @RequestParam(value = "limit", defaultValue = "8") int limit
    ) {
        String normalizedCollection = normalizeCollection(collection);
        int normalizedOffset = Math.max(offset, 0);
        int normalizedLimit = Math.max(1, Math.min(limit, MAX_PRODUCT_PAGE_SIZE));
        return loadProductPage(normalizedCollection, normalizedOffset, normalizedLimit);
    }

    @GetMapping({"/product-detail", "/product-detail.html"})
    public String productDetail(@RequestParam(value = "id", required = false) Long itemId, Model model) {
        List<ProductView> products = loadProductsWithFallback();
        ProductView selected = itemId == null
                ? products.stream().findFirst().orElse(null)
                : products.stream().filter(p -> itemId.equals(p.getId())).findFirst().orElse(products.stream().findFirst().orElse(null));

        model.addAttribute("products", products);
        model.addAttribute("selectedProduct", selected);
        return "product-detail";
    }

    @GetMapping({"/blog", "/blog.html"})
    public String blog(Model model) {
        List<BlogPostCard> blogPosts = buildBlogPosts(blogPostService.loadBlogPosts());
        model.addAttribute("blogPosts", blogPosts);
        model.addAttribute("heroBlogPost", blogPosts.isEmpty() ? null : blogPosts.get(0));
        model.addAttribute("secondaryBlogPosts", blogPosts.stream().skip(1).toList());
        model.addAttribute("blogCategories", blogPosts.stream().map(BlogPostCard::category).filter(value -> value != null && !value.isBlank()).distinct().toList());
        model.addAttribute("blogTags", blogPosts.stream().flatMap(post -> splitCsv(post.tags()).stream()).distinct().toList());
        List<ProductView> products = loadProductsWithFallback();
        model.addAttribute("products", products);
        model.addAttribute("featuredProducts", products.stream().limit(3).toList());
        return "blog";
    }

    @GetMapping({"/blog-detail", "/blog-detail.html"})
    public String blogDetail(@RequestParam(value = "post", required = false) Long postId, Model model) {
        List<BlogPostCard> blogPosts = buildBlogPosts(blogPostService.loadBlogPosts());
        BlogPostCard selectedPost = blogPosts.stream()
                .filter(post -> post.id().equals(postId))
                .findFirst()
                .orElse(blogPosts.stream().findFirst().orElse(null));

        model.addAttribute("selectedBlogPost", selectedPost);
        model.addAttribute("relatedBlogPosts", selectedPost == null ? List.of() : blogPosts.stream().filter(post -> !post.id().equals(selectedPost.id())).toList());
        model.addAttribute("blogCategories", blogPosts.stream().map(BlogPostCard::category).filter(value -> value != null && !value.isBlank()).distinct().toList());
        model.addAttribute("blogTags", blogPosts.stream().flatMap(post -> splitCsv(post.tags()).stream()).distinct().toList());
        List<ProductView> products = loadProductsWithFallback();
        model.addAttribute("featuredProducts", products.stream().limit(3).toList());
        return "blog-detail";
    }

    @GetMapping("/promocodes/{id}")
    public String promoDetail(@PathVariable("id") Long promoCodeId, Model model) {
        PromoDetailDto promoDetail = customerPromoCodeService.getPromoDetail(promoCodeId);
        model.addAttribute("promoDetail", promoDetail);
        return "promocode-detail";
    }

    @PostMapping("/promocodes/{id}/collect")
    public String collectPromoCodeFromDetail(
            @PathVariable("id") Long promoCodeId,
            RedirectAttributes redirectAttributes
    ) {
        try {
            customerPromoCodeService.collectPromoCode(promoCodeId);
            redirectAttributes.addFlashAttribute("promoSuccessMessage", "Promo code collected successfully.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("promoErrorMessage", ex.getMessage());
        }
        return "redirect:/promocodes/" + promoCodeId;
    }

    @GetMapping({"/about", "/about.html"})
    public String about(Model model) {
        AboutSetupResponse aboutSetup = settingsService.getAboutSetup();
        model.addAttribute("aboutSetup", aboutSetup);
        return "about";
    }

    @GetMapping({"/contact", "/contact.html"})
    public String contact(Model model) {
        if (!model.containsAttribute("contactForm")) {
            model.addAttribute("contactForm", new ContactMessageRequest());
        }
        model.addAttribute("contactSupportEmail", contactMailService.getConfiguredContactEmail());
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(
            @Valid @ModelAttribute("contactForm") ContactMessageRequest contactForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.contactForm", bindingResult);
            redirectAttributes.addFlashAttribute("contactForm", contactForm);
            redirectAttributes.addFlashAttribute("contactErrorMessage", "Please fix the highlighted contact details.");
            return "redirect:/contact";
        }

        try {
            contactMailService.sendContactMessage(contactForm);
            redirectAttributes.addFlashAttribute("contactSuccessMessage", "Message sent successfully. We will get back to you soon.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("contactErrorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("contactForm", contactForm);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("contactErrorMessage", "Unable to send your message right now. Please try again later.");
            redirectAttributes.addFlashAttribute("contactForm", contactForm);
        }

        return "redirect:/contact";
    }

    @GetMapping({"/shoping-cart", "/shoping-cart.html"})
    public String shopingCart(Model model) {
        CollectionSummaryDto cartSummary = customerCollectionService.getCartSummaryOrEmpty();
        List<CartLineView> cartLines = cartSummary.items().stream()
                .map(item -> new CartLineView(
                        item,
                        item.getPriceDisplay(),
                        isItemAvailable(item.getItemStatus()) ? "Available" : "Sold"
                ))
                .toList();
        int availableTotal = cartLines.stream()
                .filter(line -> "Available".equals(line.availabilityLabel()))
                .map(CartLineView::item)
                .map(CollectionItemDto::getPriceDisplay)
                .mapToInt(this::parseDisplayAmount)
                .sum();
        model.addAttribute("cartSummary", cartSummary);
        model.addAttribute("cartLines", cartLines);
        model.addAttribute("hasAvailableCartItems", cartLines.stream().anyMatch(line -> "Available".equals(line.availabilityLabel())));
        model.addAttribute("availableCartItemCount", cartLines.stream().filter(line -> "Available".equals(line.availabilityLabel())).count());
        model.addAttribute("checkoutTotalDisplay", "NPR " + availableTotal);
        if (!model.containsAttribute("checkoutForm")) {
            model.addAttribute("checkoutForm", new CartCheckoutRequest());
        }
        return "shoping-cart";
    }

    @GetMapping("/donate")
    public String donate(
            @RequestParam(value = "edit", required = false) Long editDonationId,
            Model model
    ) {
        if (!model.containsAttribute("donationForm")) {
            if (editDonationId != null) {
                try {
                    model.addAttribute("donationForm", donationService.getEditableDonation(editDonationId));
                    model.addAttribute("editingDonationId", editDonationId);
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    model.addAttribute("donationForm", new DonationRequest());
                    model.addAttribute("errorMessage", ex.getMessage());
                }
            } else {
                model.addAttribute("donationForm", new DonationRequest());
            }
        }
        model.addAttribute("donations", donationService.getMyDonations());
        return "donate";
    }

    @PostMapping("/donations")
    public String createDonation(
            @Valid @ModelAttribute("donationForm") DonationRequest donationForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        validateDonationImage("donationForm", donationForm, bindingResult, true);

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.donationForm", bindingResult);
            redirectAttributes.addFlashAttribute("donationForm", donationForm);
            redirectAttributes.addFlashAttribute("errorMessage", "Please fix the highlighted donation details.");
            return "redirect:/donate";
        }

        try {
            donationService.createDonation(donationForm);
            redirectAttributes.addFlashAttribute("successMessage", "Donation pickup request submitted successfully.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("donationForm", donationForm);
        } catch (Exception ex) {
            ex.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to submit donation request. Please try again.");
            redirectAttributes.addFlashAttribute("donationForm", donationForm);
        }

        return "redirect:/donate";
    }

    @PostMapping("/donations/{id}/edit")
    public String updateDonation(
            @PathVariable("id") Long donationId,
            @Valid @ModelAttribute("donationForm") DonationRequest donationForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        validateDonationImage("donationForm", donationForm, bindingResult, false);

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.donationForm", bindingResult);
            redirectAttributes.addFlashAttribute("donationForm", donationForm);
            redirectAttributes.addFlashAttribute("editingDonationId", donationId);
            redirectAttributes.addFlashAttribute("errorMessage", "Please fix the highlighted donation details.");
            return "redirect:/donate?edit=" + donationId;
        }

        try {
            donationService.updateDonation(donationId, donationForm);
            redirectAttributes.addFlashAttribute("successMessage", "Donation request updated successfully.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("donationForm", donationForm);
            redirectAttributes.addFlashAttribute("editingDonationId", donationId);
            return "redirect:/donate?edit=" + donationId;
        } catch (Exception ex) {
            ex.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to update donation request. Please try again.");
            redirectAttributes.addFlashAttribute("donationForm", donationForm);
            redirectAttributes.addFlashAttribute("editingDonationId", donationId);
            return "redirect:/donate?edit=" + donationId;
        }

        return "redirect:/donate";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("title", "All Products");
        model.addAttribute("description", "Browse every available item");
        model.addAttribute("products", loadProductsWithFallback());
        return "products";
    }

    @ResponseBody
    @GetMapping("/api/items/{id}/quick-view")
    public StorefrontQuickViewDto quickView(@PathVariable("id") Long itemId) {
        StorefrontQuickViewDto quickView = itemRepository.findStorefrontQuickViewById(itemId);
        if (quickView == null) {
            throw new ResponseStatusException(NOT_FOUND, "Item not found");
        }
        quickView.setPrimaryImage(imageStorageService.resolveProductImageUrl(quickView.getPrimaryImage()));
        quickView.setSecondaryImage(imageStorageService.resolveProductImageUrl(quickView.getSecondaryImage(), quickView.getPrimaryImage()));
        return quickView;
    }

    @GetMapping("/items/new")
    public String newItemForm(Model model) {
        return "redirect:/items/manage";
    }

    @GetMapping("/items/mine")
    public String myItems(Model model) {
        return "redirect:/items/manage";
    }

    @GetMapping("/items/manage")
    public String manageItems(Model model) {
        if (!model.containsAttribute("itemForm")) {
            model.addAttribute("itemForm", new AddItemRequest());
        }
        model.addAttribute("itemCategories", ItemCategory.values());
        model.addAttribute("itemGenders", ItemGender.values());
        model.addAttribute("itemTypes", List.of(ItemType.SELL, ItemType.RECYCLE));
        model.addAttribute("items", customerItemService.getMyItems());
        PromoCollectionSummaryDto promoSummary = customerPromoCodeService.getMyPromoSummary();
        model.addAttribute("totalTokens", promoSummary.getWalletTokens());
        model.addAttribute("promoSummary", promoSummary);
        return "items-manage";
    }

    @PostMapping("/items")
    public String createItem(
            @Valid @ModelAttribute("itemForm") AddItemRequest itemForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        validateCategory("itemForm", itemForm, bindingResult);
        validateGender("itemForm", itemForm, bindingResult);
        validateListingPrice("itemForm", itemForm, bindingResult);
        validateRecycleDetails("itemForm", itemForm, bindingResult);

        if (itemForm.getPrimaryImageFile() == null || itemForm.getPrimaryImageFile().isEmpty()) {
            bindingResult.addError(new FieldError("itemForm", "primaryImageFile", "Primary image is required"));
        }

        if (itemForm.getSecondaryImageFile() != null && !itemForm.getSecondaryImageFile().isEmpty()) {
            String contentType = itemForm.getSecondaryImageFile().getContentType();
            if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
                bindingResult.addError(new FieldError("itemForm", "secondaryImageFile", "Only image uploads are allowed"));
            }
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.itemForm", bindingResult);
            redirectAttributes.addFlashAttribute("itemForm", itemForm);
            return "redirect:/items/manage";
        }

        try {
            customerItemService.createItem(itemForm);
            redirectAttributes.addFlashAttribute("successMessage", "Item submitted for verification!");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("itemForm", itemForm);
            return "redirect:/items/manage";
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("itemForm", itemForm);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to save your item. Please try again.");
            redirectAttributes.addFlashAttribute("itemForm", itemForm);
        }

        return "redirect:/items/manage";
    }

    @PostMapping("/items/promocodes/collect")
    public String collectPromoCode(
            @RequestParam("code") String code,
            RedirectAttributes redirectAttributes
    ) {
        try {
            customerPromoCodeService.collectPromoCode(code);
            redirectAttributes.addFlashAttribute("promoSuccessMessage", "Promo code collected successfully.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("promoErrorMessage", ex.getMessage());
        }
        return "redirect:/items/manage";
    }

    @PostMapping("/items/{itemId}/edit")
    public String updateItem(
            @org.springframework.web.bind.annotation.PathVariable("itemId") Long itemId,
            @Valid @ModelAttribute("editItemForm") AddItemRequest itemForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        validateCategory("editItemForm", itemForm, bindingResult);
        validateGender("editItemForm", itemForm, bindingResult);
        validateListingPrice("editItemForm", itemForm, bindingResult);
        validateRecycleDetails("editItemForm", itemForm, bindingResult);

        if (itemForm.getPrimaryImageFile() != null && !itemForm.getPrimaryImageFile().isEmpty()) {
            String contentType = itemForm.getPrimaryImageFile().getContentType();
            if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
                bindingResult.addError(new FieldError("editItemForm", "primaryImageFile", "Only image uploads are allowed"));
            }
        }

        if (itemForm.getSecondaryImageFile() != null && !itemForm.getSecondaryImageFile().isEmpty()) {
            String contentType = itemForm.getSecondaryImageFile().getContentType();
            if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
                bindingResult.addError(new FieldError("editItemForm", "secondaryImageFile", "Only image uploads are allowed"));
            }
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/items/manage";
        }

        try {
            customerItemService.updateItem(itemId, itemForm);
            redirectAttributes.addFlashAttribute("successMessage", "Item updated and submitted for verification!");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to update your item. Please try again.");
        }

        return "redirect:/items/manage";
    }

    @ModelAttribute("collections")
    public List<CollectionView> collections() {
        return List.of(
                new CollectionView(1L, "Men", "men"),
                new CollectionView(2L, "Women", "women")
        );
    }

    @ModelAttribute("itemCount")
    public int itemCount() {
        return 2;
}

    @ModelAttribute("categoryTags")
    public List<String> categoryTags() {
        return List.of("Streetwear", "Minimal edits", "Denim lab", "Athleisure", "Vintage core", "Off-duty");
    }

    @ModelAttribute("activePage")
    public String activePage(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path == null || path.isBlank()) {
            return "home";
        }
        if (path.equals("/") || path.equals("/index.html")) {
            return "home";
        }
        if (path.startsWith("/product")) {
            return "product";
        }
        if (path.startsWith("/blog")) {
            return "blog";
        }
        if (path.startsWith("/promocodes")) {
            return "promocodes";
        }
        if (path.startsWith("/about")) {
            return "about";
        }
        if (path.startsWith("/contact")) {
            return "contact";
        }
        if (path.startsWith("/shoping-cart")) {
            return "cart";
        }
        if (path.startsWith("/donate") || path.startsWith("/donations")) {
            return "donate";
        }
        if (path.startsWith("/items/manage") || path.startsWith("/items/new") || path.startsWith("/items/mine")) {
            return "listings";
        }
        return "";
    }

    private void validateCategory(String objectName, AddItemRequest itemForm, BindingResult bindingResult) {
        if (ItemType.RECYCLE.equals(itemForm.getItemType())) {
            return;
        }

        if (itemForm.getCategory() == null) {
            bindingResult.addError(new FieldError(objectName, "category", "Category is required"));
            return;
        }

        if (ItemCategory.OTHER.equals(itemForm.getCategory())) {
            if (itemForm.getCustomCategory() == null || itemForm.getCustomCategory().isBlank()) {
                bindingResult.addError(new FieldError(objectName, "customCategory", "Please specify the category"));
            }
        }
    }

    private void validateGender(String objectName, AddItemRequest itemForm, BindingResult bindingResult) {
        if (ItemType.RECYCLE.equals(itemForm.getItemType())) {
            return;
        }
        if (itemForm.getGender() == null) {
            bindingResult.addError(new FieldError(objectName, "gender", "Please select the intended gender"));
        }
    }

    private void validateListingPrice(String objectName, AddItemRequest itemForm, BindingResult bindingResult) {
        if (ItemType.SELL.equals(itemForm.getItemType()) && itemForm.getPrice() == null) {
            bindingResult.addError(new FieldError(objectName, "price", "Price is required"));
        }
    }

    private void validateRecycleDetails(String objectName, AddItemRequest itemForm, BindingResult bindingResult) {
        if (!ItemType.RECYCLE.equals(itemForm.getItemType())) {
            return;
        }
        if (itemForm.getRecycleItemCount() == null || itemForm.getRecycleItemCount() < 1) {
            bindingResult.addError(new FieldError(objectName, "recycleItemCount", "Approximate clothes count is required"));
        }
        if (itemForm.getRecycleApproxWeightKg() == null || itemForm.getRecycleApproxWeightKg().compareTo(BigDecimal.ZERO) <= 0) {
            bindingResult.addError(new FieldError(objectName, "recycleApproxWeightKg", "Approximate clothes weight is required"));
        }
        if (itemForm.getRecycleCondition() == null || itemForm.getRecycleCondition().isBlank()) {
            bindingResult.addError(new FieldError(objectName, "recycleCondition", "Clothes condition is required"));
        }
    }

    private void validateDonationImage(
            String objectName,
            DonationRequest donationForm,
            BindingResult bindingResult,
            boolean required
    ) {
        if (donationForm.getCollectionImageFile() == null || donationForm.getCollectionImageFile().isEmpty()) {
            if (required) {
                bindingResult.addError(new FieldError(objectName, "collectionImageFile", "Collection image is required"));
            }
            return;
        }

        String contentType = donationForm.getCollectionImageFile().getContentType();
        if (contentType == null || !contentType.toLowerCase().startsWith("image/")) {
            bindingResult.addError(new FieldError(objectName, "collectionImageFile", "Only image uploads are allowed"));
        }
    }

    private List<ProductView> loadProductsWithFallback() {
        List<ProductView> products = itemRepository.listStorefrontProductViews();
        products = products.stream().map(this::withResolvedProductImages).toList();
        String currentUserName = resolveCurrentUserName();
        if (currentUserName == null || currentUserName.isBlank()) {
            return products;
        }
        return products.stream()
                .filter(product -> product.getSellerName() == null
                        || !product.getSellerName().trim().equalsIgnoreCase(currentUserName.trim()))
                .toList();
    }

    private ProductPage loadProductPage(String collection, int offset, int limit) {
        String currentUserName = resolveCurrentUserName();
        List<ProductView> products = itemRepository.listStorefrontProductViewsPage(collection, currentUserName, limit, offset);
        products = products.stream().map(this::withResolvedProductImages).toList();
        long total = itemRepository.countStorefrontProductViews(collection, currentUserName);
        return new ProductPage(products, offset, limit, total, offset + products.size() < total);
    }

    private ProductView withResolvedProductImages(ProductView product) {
        product.setPrimaryImage(imageStorageService.resolveProductImageUrl(product.getPrimaryImage()));
        product.setSecondaryImage(imageStorageService.resolveProductImageUrl(product.getSecondaryImage(), product.getPrimaryImage()));
        return product;
    }

    private String resolveCurrentUserName() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken
                || authentication.getName() == null
                || authentication.getName().isBlank()) {
            return null;
        }
        return userRepository.findByPhone(authentication.getName())
                .map(user -> user.getUsername())
                .orElse(null);
    }

    private String normalizeCollection(String collection) {
        if (collection == null || collection.isBlank()) {
            return "all";
        }
        String normalized = collection.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "men", "women", "accessories", "all" -> normalized;
            default -> "all";
        };
    }

    private List<ProductView> filterProductsByCollection(String collection, List<ProductView> products) {
        return products.stream()
                .filter(product -> matchesCollection(product, collection))
                .toList();
    }

    private boolean matchesCollection(ProductView product, String collection) {
        if ("all".equals(collection)) {
            return true;
        }

        String category = normalizeProductValue(product.getCategory());
        String gender = normalizeProductValue(product.getGender());
        boolean accessory = isAccessoryCategory(category);

        return switch (collection) {
            case "accessories" -> accessory;
            case "men" -> !accessory && ("MALE".equals(gender) || "UNISEX".equals(gender));
            case "women" -> !accessory && ("FEMALE".equals(gender) || "UNISEX".equals(gender));
            default -> true;
        };
    }

    private List<String> splitCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Stream.of(csv.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();
    }

    private String normalizeProductValue(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.trim()
                .replace('-', '_')
                .replace(' ', '_')
                .toUpperCase(Locale.ROOT);
    }

    private boolean isAccessoryCategory(String category) {
        return "ACCESSORY".equals(category) || "ACCESSORIES".equals(category);
    }

    private List<BlogPostCard> buildBlogPosts(List<BlogPostItemResponse> posts) {
        return posts.stream()
                .map(post -> new BlogPostCard(
                        post.getId(),
                        post.getTitle(),
                        post.getExcerpt(),
                        post.getCategory(),
                        post.getAuthor(),
                        post.getPublishDate(),
                        post.getCommentsLabel(),
                        post.getImage(),
                        post.getDetailParagraphOne(),
                        post.getDetailQuote(),
                        post.getDetailParagraphTwo(),
                        post.getDetailParagraphThree(),
                        post.getTags()
                ))
                .toList();
    }

    private List<DiscoveryEntry> buildDiscoveryEntries() {
        List<DiscoveryEntry> promoEntries = customerPromoCodeService.getFeaturedPromoCodes().stream()
                .map(promo -> new DiscoveryEntry(
                        "Promo",
                        promo.getTitle(),
                        promo.getDescription() == null || promo.getDescription().isBlank()
                                ? (promo.getPromoType() != null && promo.getPromoType().name().equals("FREE_LISTING")
                                    ? promo.getFreeListingCount() + " free listing" + (promo.getFreeListingCount() != null && promo.getFreeListingCount() > 1 ? "s" : "") + " for your next item."
                                    : promo.getTokenValue() + " token credit for your next listing.")
                                : promo.getDescription(),
                        promo.getValidUntil() != null ? "Valid until " + promo.getValidUntil().toLocalDate() : "No expiry set",
                        "Collect Promo",
                        "/promocodes/" + promo.getId(),
                        promo.getImage(),
                        "promo"
                ))
                .toList();

        List<DiscoveryEntry> blogEntries = buildBlogPosts(blogPostService.loadBlogPosts()).stream()
                .limit(3)
                .map(post -> new DiscoveryEntry(
                        "Blog",
                        post.title(),
                        post.excerpt(),
                        post.category(),
                        "Read Story",
                        "/blog-detail?post=" + post.id(),
                        post.image(),
                        "blog"
                ))
                .toList();

        return Stream.concat(promoEntries.stream(), blogEntries.stream())
                .limit(4)
                .toList();
    }

    public record BlogPostCard(
            Long id,
            String title,
            String excerpt,
            String category,
            String author,
            String date,
            String comments,
            String image,
            String detailParagraphOne,
            String detailQuote,
            String detailParagraphTwo,
            String detailParagraphThree,
            String tags
    ) {
    }

    public record HeroSlide(
            String image,
            String subHeading,
            String heading
    ) {
    }

    public record ProductPage(
            List<ProductView> products,
            int offset,
            int limit,
            long total,
            boolean hasMore
    ) {
    }

    public record CartLineView(
            CollectionItemDto item,
            String lineTotalDisplay,
            String availabilityLabel
    ) {
    }

    public record DiscoveryEntry(
            String eyebrow,
            String title,
            String excerpt,
            String meta,
            String ctaLabel,
            String href,
            String image,
            String type
    ) {
    }

    private boolean isItemAvailable(String itemStatus) {
        if (itemStatus == null || itemStatus.isBlank()) {
            return false;
        }
        return !"SOLD".equalsIgnoreCase(itemStatus.trim());
    }

    private int parseDisplayAmount(String priceDisplay) {
        if (priceDisplay == null || priceDisplay.isBlank()) {
            return 0;
        }
        String digits = priceDisplay.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return 0;
        }
        return Integer.parseInt(digits);
    }
}
