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
                new ProductView(1L, "Minimal Chair", "minimal-chair", "$120", "/images/chair.jpg"),
                new ProductView(2L, "Modern Lamp", "modern-lamp", "$80", "/images/lamp.jpg"),
                new ProductView(3L, "Wooden Table", "wooden-table", "$250", "/images/table.jpg")
        ));

        return "home";
    }

    @ModelAttribute("collections")
    public List<CollectionView> collections() {
        return List.of(
                new CollectionView(1L, "Furniture", "furniture"),
                new CollectionView(2L, "Lighting", "lighting")
        );
    }

    @ModelAttribute("itemCount")
    public int itemCount() {
        return 2;
    }
}
