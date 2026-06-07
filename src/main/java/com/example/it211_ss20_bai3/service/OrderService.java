package com.example.it211_ss20_bai3.service;

import com.example.it211_ss20_bai3.dto.OrderSummaryDTO;
import com.example.it211_ss20_bai3.entity.AppUser;
import com.example.it211_ss20_bai3.entity.OrderItem;
import com.example.it211_ss20_bai3.entity.OrderStatus;
import com.example.it211_ss20_bai3.entity.PurchaseOrder;
import com.example.it211_ss20_bai3.repository.AppUserRepository;
import com.example.it211_ss20_bai3.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final PurchaseOrderRepository orderRepository;
    private final AppUserRepository userRepository;

    public OrderSummaryDTO getMySummary() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<PurchaseOrder> orders = orderRepository.findByUserId(user.getId());


        List<PurchaseOrder> completedOrders = orders.stream()
                .filter(order -> order.getStatus() == OrderStatus.COMPLETED)
                .toList();

        double totalSpent = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice().doubleValue())
                .sum();


        List<String> purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());


        return OrderSummaryDTO.builder()
                .total_spent(totalSpent)
                .purchased_items(purchasedItems)
                .build();
    }
}
