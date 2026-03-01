package com.sattaPatta.Controller;

import com.sattaPatta.DTO.Item.AddItemRequest;
import com.sattaPatta.Enums.ItemType;
import com.sattaPatta.Models.CollectionView;
import com.sattaPatta.Models.Item;
import com.sattaPatta.Models.ProductView;
import com.sattaPatta.Repositories.ItemRepository;
import com.sattaPatta.service.CustomerItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CustomerItemService customerItemService;
    private final ItemRepository itemRepository;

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
    public String product() {
        return "product";
    }

    @GetMapping({"/product-detail", "/product-detail.html"})
    public String productDetail() {
        return "product-detail";
    }

    @GetMapping({"/blog", "/blog.html"})
    public String blog() {
        return "blog";
    }

    @GetMapping({"/blog-detail", "/blog-detail.html"})
    public String blogDetail() {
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

    @GetMapping({"/home-02", "/home-02.html"})
    public String home02() {
        return "home-02";
    }

    @GetMapping({"/home-03", "/home-03.html"})
    public String home03() {
        return "home-03";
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
        if (!model.containsAttribute("itemForm")) {
            model.addAttribute("itemForm", new AddItemRequest());
        }
        model.addAttribute("itemTypes", ItemType.values());
        return "add-item";
    }

    @PostMapping("/items")
    public String createItem(
            @Valid @ModelAttribute("itemForm") AddItemRequest itemForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.itemForm", bindingResult);
            redirectAttributes.addFlashAttribute("itemForm", itemForm);
            return "redirect:/items/new";
        }

        try {
            customerItemService.createItem(itemForm);
            redirectAttributes.addFlashAttribute("successMessage", "Item submitted for verification!");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            redirectAttributes.addFlashAttribute("itemForm", itemForm);
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unable to save your item. Please try again.");
            redirectAttributes.addFlashAttribute("itemForm", itemForm);
        }

        return "redirect:/items/new";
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
        if (path.startsWith("/home-02")) {
            return "home-02";
        }
        if (path.startsWith("/home-03")) {
            return "home-03";
        }
        return "";
    }

    private List<ProductView> loadProductsWithFallback() {
        List<ProductView> liveProducts = itemRepository.findByIsDeletedFalseOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToProductView)
                .toList();

        if (liveProducts.isEmpty()) {
            return List.of(
                    new ProductView(1L, "Sweater", "minimal-chair", "NPR 1200", "/images/sweater.png"),
                    new ProductView(2L, "Jeans", "modern-lamp", "NPR 800", "/images/jeans.png"),
                    new ProductView(3L, "Jacket", "wooden-table", "NPR 2500", "/images/jacket.png")
            );
        }

        return liveProducts;
    }

    private ProductView mapToProductView(Item item) {
        String price = item.getPrice() != null ? "NPR " + item.getPrice() : "NPR --";
        String slug = "item-" + item.getId();
        String primaryImage = item.getPrimaryImage() != null
                ? "/images/uploads/" + item.getPrimaryImage()
                : "/images/sweater.png";

        ProductView view = new ProductView();
        view.setId(item.getId());
        view.setName(item.getTitle());
        view.setSlug(slug);
        view.setPriceDisplay(price);
        view.setPrimaryImage(primaryImage);
        return view;
    }
}
