package org.example.consolemvc.repository;

import org.example.consolemvc.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(String orderId);
    List<Order> findAll();
    boolean update(Order order);
    boolean deleteById(String orderId);
}
