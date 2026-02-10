package com.sattaPatta.config;

import com.sattaPatta.entity.CustomerOrder;
import com.sattaPatta.entity.Product;
import com.sattaPatta.enums.OrderStatus;
import com.sattaPatta.repository.CustomerOrderRepository;
import com.sattaPatta.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(ProductRepository productRepository, CustomerOrderRepository orderRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                AtomicInteger iterator = new AtomicInteger(1);
                List<Product> products = List.of(
                        createProduct("Selvedge Denim Jacket", "Outerwear", "Excellent", "168.00", 6, iterator.getAndIncrement()),
                        createProduct("Retro Leather Satchel", "Accessories", "Good", "92.00", 3, iterator.getAndIncrement()),
                        createProduct("Cropped Puffer Vest", "Outerwear", "New", "120.00", 4, iterator.getAndIncrement()),
                        createProduct("Patchwork Hoodie", "Knitwear", "Good", "58.00", 7, iterator.getAndIncrement()),
                        createProduct("Hand Loomed Rug", "Home", "Vintage", "210.00", 2, iterator.getAndIncrement())
                );
                productRepository.saveAll(products);
            }

            if (orderRepository.count() == 0) {
                List<CustomerOrder> orders = List.of(
                        createOrder("ORD-1042", "Aarav Shah", "120.00", OrderStatus.COMPLETED, 1),
                        createOrder("ORD-1041", "Diya Patel", "86.00", OrderStatus.PROCESSING, 2),
                        createOrder("ORD-1040", "Kabir Verma", "224.00", OrderStatus.PENDING, 3),
                        createOrder("ORD-1039", "Rhea Kapoor", "58.00", OrderStatus.COMPLETED, 4),
                        createOrder("ORD-1038", "Vivaan Iyer", "210.00", OrderStatus.PENDING, 5),
                        createOrder("ORD-1037", "Sara Ali", "92.00", OrderStatus.CANCELLED, 6)
                );
                orderRepository.saveAll(orders);
            }
        };
    }

    private Product createProduct(String name, String category, String condition, String price, int stock, int minusDays) {
        Product product = new Product();
        product.setName(name);
        product.setCategory(category);
        product.setConditionLabel(condition);
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setStatus(stock > 0 ? "LIVE" : "DRAFT");
        product.setDescription("Curated " + name.toLowerCase() + " sourced from premium collectors.");
        product.setImageUrl("https://images.unsplash.com/photo-1475180098004-ca77a66827be?w=800");
        product.setCreatedAt(Instant.now().minus(minusDays, ChronoUnit.DAYS));
        return product;
    }

    private CustomerOrder createOrder(String number, String customer, String total, OrderStatus status, int minusDays) {
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(number);
        order.setCustomerName(customer);
        order.setCustomerPhone("+91-98" + number.substring(4));
        order.setTotal(new BigDecimal(total));
        order.setMarketplaceFee(new BigDecimal(total).multiply(BigDecimal.valueOf(0.12)));
        order.setStatus(status);
        order.setOrderedAt(Instant.now().minus(minusDays, ChronoUnit.DAYS));
        return order;
    }
}
