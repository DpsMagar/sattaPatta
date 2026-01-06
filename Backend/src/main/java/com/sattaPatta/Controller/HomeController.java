package com.sattaPatta.Controller;

import com.sattaPatta.Models.CollectionView;
import com.sattaPatta.Models.ProductView;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.List;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Model model) {
        System.out.println("We are here");

        model.addAttribute("title", "Featured Products");
        model.addAttribute("description", "Handpicked favorites");

        model.addAttribute("products", List.of(
                new ProductView(1L, "Sweater", "minimal-chair", "$120", "/images/sweater.png"),
                new ProductView(2L, "Jeans", "modern-lamp", "$80", "/images/jeans.png"),
                new ProductView(3L, "Jacket", "wooden-table", "$250", "/images/jacket.png")
        ));

        return "home";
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
}
