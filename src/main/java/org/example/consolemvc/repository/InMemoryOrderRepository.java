package org.example.consolemvc.repository;

import org.example.consolemvc.model.Order;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryOrderRepository implements OrderRepository {

    private final Map<String, Order> store = new LinkedHashMap<>();

    @Override
    public void save(Order order) {
        if (order == null) throw new IllegalArgumentException("order는 null일 수 없습니다.");
        store.put(order.getOrderId(), order);
    }

    @Override
    public Optional<Order> findById(String orderId) {
        if (orderId == null) return Optional.empty();
        return Optional.ofNullable(store.get(orderId));
    }

    @Override
    public List<Order> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public boolean update(Order order) {
        if (order == null) return false;
        if (!store.containsKey(order.getOrderId())) return false;
        store.put(order.getOrderId(), order);
        return true;
    }

    @Override
    public boolean deleteById(String orderId) {
        if (orderId == null) return false;
        return store.remove(orderId) != null;
    }
}
