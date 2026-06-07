package com.example.it211_ss20_bai3.config;

import com.example.it211_ss20_bai3.entity.*;
import com.example.it211_ss20_bai3.repository.OrderItemRepository;
import com.example.it211_ss20_bai3.repository.ProductRepository;
import com.example.it211_ss20_bai3.repository.PurchaseOrderRepository;
import com.example.it211_ss20_bai3.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AuthService authService;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository orderRepository;

    @Override
    public void run(String... args) throws Exception {
        AppUser user = AppUser.builder()
                .username("testuser")
                .password("password123")
                .email("test@example.com")
                .build();
        authService.register(user);

        Product p1 = Product.builder().name("Laptop").price(BigDecimal.valueOf(1000)).build();
        Product p2 = Product.builder().name("Mouse").price(BigDecimal.valueOf(50)).build();
        Product p3 = Product.builder().name("Keyboard").price(BigDecimal.valueOf(80)).build();
        productRepository.saveAll(List.of(p1, p2, p3));


        PurchaseOrder o1 = PurchaseOrder.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.COMPLETED)
                .build();
        orderRepository.save(o1);

        OrderItem i1 = OrderItem.builder().order(o1).product(p1).quantity(1).unitPrice(p1.getPrice()).build();
        OrderItem i2 = OrderItem.builder().order(o1).product(p2).quantity(2).unitPrice(p2.getPrice()).build();
        o1.setItems(List.of(i1, i2));
        orderRepository.save(o1);

        PurchaseOrder o2 = PurchaseOrder.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .build();
        orderRepository.save(o2);

        OrderItem i3 = OrderItem.builder().order(o2).product(p3).quantity(1).unitPrice(p3.getPrice()).build();
        o2.setItems(List.of(i3));
        orderRepository.save(o2);

        PurchaseOrder o3 = PurchaseOrder.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.COMPLETED)
                .build();
        orderRepository.save(o3);

        OrderItem i4 = OrderItem.builder().order(o3).product(p2).quantity(1).unitPrice(p2.getPrice()).build();
        o3.setItems(List.of(i4));
        orderRepository.save(o3);
    }
}
