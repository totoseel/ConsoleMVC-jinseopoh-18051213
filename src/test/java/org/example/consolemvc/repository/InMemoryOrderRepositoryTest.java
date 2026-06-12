package org.example.consolemvc.repository;

import org.example.consolemvc.model.Order;
import org.example.consolemvc.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryOrderRepositoryTest {

    private InMemoryOrderRepository repo;
    private final LocalDateTime NOW = LocalDateTime.of(2026, 6, 12, 9, 0, 0);

    private Order order(String id) {
        return new Order(id, "SMP-A1", OrderStatus.PENDING, 100, NOW);
    }

    @BeforeEach
    void setUp() {
        repo = new InMemoryOrderRepository();
    }

    @Test
    void save_후_findById로_조회된다() {
        repo.save(order("ORD-001"));
        assertTrue(repo.findById("ORD-001").isPresent());
    }

    @Test
    void save에_null이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> repo.save(null));
    }

    @Test
    void findById_존재하지_않으면_empty() {
        assertTrue(repo.findById("없는ID").isEmpty());
    }

    @Test
    void findById에_null이면_empty() {
        assertTrue(repo.findById(null).isEmpty());
    }

    @Test
    void findAll_저장된_모든_주문을_반환한다() {
        repo.save(order("ORD-001"));
        repo.save(order("ORD-002"));
        assertEquals(2, repo.findAll().size());
    }

    @Test
    void findAll_반환값은_내부_리스트와_독립적이다() {
        repo.save(order("ORD-001"));
        List<Order> result = repo.findAll();
        result.clear();
        assertEquals(1, repo.findAll().size());
    }

    @Test
    void findAll_비어있으면_빈리스트() {
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void update_성공하면_true를_반환하고_데이터가_변경된다() {
        repo.save(order("ORD-001"));
        Order updated = new Order("ORD-001", "SMP-B2", OrderStatus.COMPLETED, 50, NOW);
        assertTrue(repo.update(updated));
        Optional<Order> found = repo.findById("ORD-001");
        assertTrue(found.isPresent());
        assertEquals(OrderStatus.COMPLETED, found.get().getStatus());
        assertEquals(50, found.get().getQuantity());
    }

    @Test
    void update_여러_항목_중_마지막_항목을_변경한다() {
        repo.save(order("ORD-001"));
        repo.save(order("ORD-002"));
        Order updated = new Order("ORD-002", "SMP-C3", OrderStatus.IN_PROGRESS, 75, NOW);
        assertTrue(repo.update(updated));
        assertEquals(OrderStatus.IN_PROGRESS, repo.findById("ORD-002").orElseThrow().getStatus());
    }

    @Test
    void update_존재하지_않는_주문이면_false() {
        assertFalse(repo.update(order("없는ID")));
    }

    @Test
    void update에_null이면_false() {
        assertFalse(repo.update(null));
    }

    @Test
    void deleteById_성공하면_true이고_조회_안_된다() {
        repo.save(order("ORD-001"));
        assertTrue(repo.deleteById("ORD-001"));
        assertTrue(repo.findById("ORD-001").isEmpty());
    }

    @Test
    void deleteById_존재하지_않으면_false() {
        assertFalse(repo.deleteById("없는ID"));
    }

    @Test
    void deleteById에_null이면_false() {
        assertFalse(repo.deleteById(null));
    }
}
