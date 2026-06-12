package org.example.consolemvc.controller;

import org.example.consolemvc.model.Order;
import org.example.consolemvc.model.OrderStatus;
import org.example.consolemvc.repository.OrderRepository;
import org.example.consolemvc.view.ConsoleView;

import java.time.LocalDateTime;
import java.util.Optional;

public class OrderController {

    private final OrderRepository repository;
    private final ConsoleView view;

    public OrderController(OrderRepository repository, ConsoleView view) {
        this.repository = repository;
        this.view = view;
    }

    public void createOrder(String orderId, String sampleId, int quantity) {
        if (orderId == null || orderId.isBlank()) {
            view.showError("orderId는 null이거나 공백일 수 없습니다.");
            return;
        }
        if (sampleId == null || sampleId.isBlank()) {
            view.showError("sampleId는 null이거나 공백일 수 없습니다.");
            return;
        }
        if (quantity <= 0) {
            view.showError("quantity는 1 이상이어야 합니다.");
            return;
        }
        if (repository.findById(orderId).isPresent()) {
            view.showError("이미 존재하는 주문ID입니다: " + orderId);
            return;
        }
        Order order = new Order(orderId, sampleId, OrderStatus.PENDING, quantity, LocalDateTime.now());
        repository.save(order);
        view.showMessage("주문이 등록되었습니다: " + orderId);
    }

    public void listOrders() {
        view.showOrders(repository.findAll());
    }

    public void updateStatus(String orderId, String statusStr) {
        if (orderId == null || orderId.isBlank()) {
            view.showError("orderId는 null이거나 공백일 수 없습니다.");
            return;
        }
        if (statusStr == null || statusStr.isBlank()) {
            view.showError("상태값은 null이거나 공백일 수 없습니다.");
            return;
        }
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.fromString(statusStr);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
            return;
        }
        Optional<Order> found = repository.findById(orderId);
        if (found.isEmpty()) {
            view.showError("존재하지 않는 주문ID입니다: " + orderId);
            return;
        }
        found.get().setStatus(newStatus);
        repository.update(found.get());
        view.showMessage("상태가 변경되었습니다: " + newStatus);
    }

    public void deleteOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            view.showError("orderId는 null이거나 공백일 수 없습니다.");
            return;
        }
        if (!repository.deleteById(orderId)) {
            view.showError("존재하지 않는 주문ID입니다: " + orderId);
            return;
        }
        view.showMessage("주문이 삭제되었습니다: " + orderId);
    }

    public void showOrder(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            view.showError("orderId는 null이거나 공백일 수 없습니다.");
            return;
        }
        view.showOrder(repository.findById(orderId).orElse(null));
    }
}
