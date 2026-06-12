package org.example.consolemvc.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private final LocalDateTime NOW = LocalDateTime.of(2026, 6, 12, 9, 0, 0);

    private Order validOrder() {
        return new Order("ORD-001", "SMP-A1", OrderStatus.PENDING, 100, NOW);
    }

    @Test
    void 정상_생성된다() {
        Order order = validOrder();
        assertEquals("ORD-001", order.getOrderId());
        assertEquals("SMP-A1", order.getSampleId());
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals(100, order.getQuantity());
        assertEquals(NOW, order.getCreatedAt());
    }

    @Test
    void orderId가_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order(null, "SMP-A1", OrderStatus.PENDING, 100, NOW));
    }

    @Test
    void orderId가_공백이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("  ", "SMP-A1", OrderStatus.PENDING, 100, NOW));
    }

    @Test
    void sampleId가_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-001", null, OrderStatus.PENDING, 100, NOW));
    }

    @Test
    void sampleId가_공백이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-001", "  ", OrderStatus.PENDING, 100, NOW));
    }

    @Test
    void status가_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-001", "SMP-A1", null, 100, NOW));
    }

    @Test
    void quantity가_0이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-001", "SMP-A1", OrderStatus.PENDING, 0, NOW));
    }

    @Test
    void quantity가_음수이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-001", "SMP-A1", OrderStatus.PENDING, -1, NOW));
    }

    @Test
    void createdAt이_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Order("ORD-001", "SMP-A1", OrderStatus.PENDING, 100, null));
    }

    @Test
    void setStatus로_상태를_변경할_수_있다() {
        Order order = validOrder();
        order.setStatus(OrderStatus.COMPLETED);
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void setStatus에_null이면_예외() {
        Order order = validOrder();
        assertThrows(IllegalArgumentException.class, () -> order.setStatus(null));
    }

    @Test
    void setQuantity로_수량을_변경할_수_있다() {
        Order order = validOrder();
        order.setQuantity(200);
        assertEquals(200, order.getQuantity());
    }

    @Test
    void setQuantity에_0이면_예외() {
        Order order = validOrder();
        assertThrows(IllegalArgumentException.class, () -> order.setQuantity(0));
    }

    @Test
    void setQuantity에_음수이면_예외() {
        Order order = validOrder();
        assertThrows(IllegalArgumentException.class, () -> order.setQuantity(-5));
    }

    @Test
    void toString이_주요_필드를_포함한다() {
        String str = validOrder().toString();
        assertTrue(str.contains("ORD-001"));
        assertTrue(str.contains("SMP-A1"));
        assertTrue(str.contains("PENDING"));
    }
}
