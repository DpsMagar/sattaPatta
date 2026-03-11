package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Admin.BlogSetupResponse;
import com.sattaPatta.DTO.Item.AddItemRequest;
import com.sattaPatta.Enums.ItemGender;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Models.CollectionView;
import com.sattaPatta.Models.ProductView;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.Services.CustomerItemService;
import com.sattaPatta.Services.admin.AdminBlogSetupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.stream.Stream;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CustomerItemService customerItemService;
    private final ItemRepository itemRepository;
    private final AdminBlogSetupService blogSetupService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("title", "Featured Products");
        model.addAttribute("description", "Handpicked favorites");
        model.addAttribute("products", loadProductsWithFallback());

        return "index";
    }

    @GetMapping({"/index.html"})
    public String indexAlias() {
        return "index";
    }

    @GetMapping({"/product", "/product.html"})
    public String product(Model model) {
        model.addAttribute("products", loadProductsWithFallback());
        return "product";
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
        BlogSetupResponse blogSetup = blogSetupService.getBlogSetup();
        List<BlogPostCard> blogPosts = buildBlogPosts(blogSetup);
        model.addAttribute("blogPosts", blogPosts);
        model.addAttribute("heroBlogPost", blogPosts.get(0));
        model.addAttribute("secondaryBlogPosts", blogPosts.stream().skip(1).toList());
        model.addAttribute("blogCategories", splitCsv(blogSetup.getBlogCategories()));
        model.addAttribute("blogTags", splitCsv(blogSetup.getBlogTags()));
        List<ProductView> products = loadProductsWithFallback();
        model.addAttribute("products", products);
        model.addAttribute("featuredProducts", products.stream().limit(3).toList());
        return "blog";
    }

    @GetMapping({"/blog-detail", "/blog-detail.html"})
    public String blogDetail(@RequestParam(value = "post", required = false) Integer postIndex, Model model) {
        BlogSetupResponse blogSetup = blogSetupService.getBlogSetup();
        List<BlogPostCard> blogPosts = buildBlogPosts(blogSetup);
        int selectedIndex = postIndex == null ? 1 : Math.max(1, Math.min(postIndex, blogPosts.size()));
        BlogPostCard selectedPost = blogPosts.get(selectedIndex - 1);

        model.addAttribute("selectedBlogPost", selectedPost);
        model.addAttribute("relatedBlogPosts", blogPosts.stream().filter(post -> post.index() != selectedPost.index()).toList());
        model.addAttribute("blogCategories", splitCsv(blogSetup.getBlogCategories()));
        model.addAttribute("blogTags", splitCsv(blogSetup.getBlogTags()));
        List<ProductView> products = loadProductsWithFallback();
        model.addAttribute("featuredProducts", products.stream().limit(3).toList());
        return "blog-detail";
    }

    @GetMapping({"/about", "/about.html"})
    public String about() {
        return "about";
    }

    @GetMapping({"/contact", "/contact.html"})
    public String contact() {
        return "contact";
    }

    @GetMapping({"/shoping-cart", "/shoping-cart.html"})
    public String shopingCart() {
        return "shoping-cart";
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("title", "All Products");
        model.addAttribute("description", "Browse every available item");
        model.addAttribute("products", loadProductsWithFallback());
        return "products";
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
        model.addAttribute("itemCategories", com.sattaPatta.Enums.ItemCategory.values());
        model.addAttribute("itemGenders", ItemGender.values());
        model.addAttribute("itemTypes", ItemType.values());
        model.addAttribute("items", customerItemService.getMyItems());
        return "items-manage";
    }

    @PostMapping("/items")
    public String createItem(
            @Valid @ModelAttribute("itemForm") AddItemRequest itemForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        validateCategory(itemForm, bindingResult);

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
        if (path.startsWith("/about")) {
            return "about";
        }
        if (path.startsWith("/contact")) {
            return "contact";
        }
        if (path.startsWith("/shoping-cart")) {
            return "cart";
        }
        if (path.startsWith("/items/manage") || path.startsWith("/items/new") || path.startsWith("/items/mine")) {
            return "listings";
        }
        return "";
    }

    private void validateCategory(AddItemRequest itemForm, BindingResult bindingResult) {
        if (itemForm.getCategory() == null || itemForm.getCategory().isBlank()) {
            bindingResult.addError(new FieldError("itemForm", "category", "Category is required"));
            return;
        }

        String category = itemForm.getCategory().trim();
        boolean known = false;
        for (com.sattaPatta.Enums.ItemCategory c : com.sattaPatta.Enums.ItemCategory.values()) {
            if (c.name().equalsIgnoreCase(category)) {
                known = true;
                break;
            }
        }

        if (!known) {
            bindingResult.addError(new FieldError("itemForm", "category", "Please choose a valid category"));
            return;
        }

        if ("OTHER".equalsIgnoreCase(category)) {
            if (itemForm.getCustomCategory() == null || itemForm.getCustomCategory().isBlank()) {
                bindingResult.addError(new FieldError("itemForm", "customCategory", "Please specify the category"));
            }
        }
    }

    private List<ProductView> loadProductsWithFallback() {
        List<ProductView> liveProducts = itemRepository.listStorefrontProductViews();

        if (liveProducts.isEmpty()) {
            return List.of(
                    new ProductView(1L, "Sweater", "minimal-chair", "NPR 1200", "/images/sweater.png"),
                    new ProductView(2L, "Jeans", "modern-lamp", "NPR 800", "/images/jeans.png"),
                    new ProductView(3L, "Jacket", "wooden-table", "NPR 2500", "/images/jacket.png")
            );
        }

        return liveProducts;
    }

    private List<String> splitCsv(String csv) {
        return Stream.of(csv.split(","))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .toList();
    }

    private List<BlogPostCard> buildBlogPosts(BlogSetupResponse blogSetup) {
        return List.of(
                new BlogPostCard(
                        1,
                        blogSetup.getBlogPostOneTitle(),
                        blogSetup.getBlogPostOneExcerpt(),
                        blogSetup.getBlogPostOneCategory(),
                        blogSetup.getBlogPostOneAuthor(),
                        blogSetup.getBlogPostOneDate(),
                        blogSetup.getBlogPostOneComments(),
                        blogSetup.getBlogPostOneImage()
                ),
                new BlogPostCard(
                        2,
                        blogSetup.getBlogPostTwoTitle(),
                        blogSetup.getBlogPostTwoExcerpt(),
                        blogSetup.getBlogPostTwoCategory(),
                        blogSetup.getBlogPostTwoAuthor(),
                        blogSetup.getBlogPostTwoDate(),
                        blogSetup.getBlogPostTwoComments(),
                        blogSetup.getBlogPostTwoImage()
                ),
                new BlogPostCard(
                        3,
                        blogSetup.getBlogPostThreeTitle(),
                        blogSetup.getBlogPostThreeExcerpt(),
                        blogSetup.getBlogPostThreeCategory(),
                        blogSetup.getBlogPostThreeAuthor(),
                        blogSetup.getBlogPostThreeDate(),
                        blogSetup.getBlogPostThreeComments(),
                        blogSetup.getBlogPostThreeImage()
                )
        );
    }

    public record BlogPostCard(
            int index,
            String title,
            String excerpt,
            String category,
            String author,
            String date,
            String comments,
            String image
    ) {
    }
}
