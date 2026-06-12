package org.example.consolemvc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {

    @Test
    void 모든_상태값이_존재한다() {
        assertNotNull(OrderStatus.PENDING);
        assertNotNull(OrderStatus.IN_PROGRESS);
        assertNotNull(OrderStatus.COMPLETED);
        assertNotNull(OrderStatus.CANCELLED);
    }

    @Test
    void valueOf로_상태를_조회할_수_있다() {
        assertEquals(OrderStatus.PENDING, OrderStatus.valueOf("PENDING"));
        assertEquals(OrderStatus.IN_PROGRESS, OrderStatus.valueOf("IN_PROGRESS"));
        assertEquals(OrderStatus.COMPLETED, OrderStatus.valueOf("COMPLETED"));
        assertEquals(OrderStatus.CANCELLED, OrderStatus.valueOf("CANCELLED"));
    }

    @Test
    void values로_전체_상태_배열을_반환한다() {
        assertEquals(4, OrderStatus.values().length);
    }

    @Test
    void fromString_대소문자_무관하게_파싱된다() {
        assertEquals(OrderStatus.PENDING, OrderStatus.fromString("pending"));
        assertEquals(OrderStatus.IN_PROGRESS, OrderStatus.fromString("in_progress"));
        assertEquals(OrderStatus.COMPLETED, OrderStatus.fromString("Completed"));
        assertEquals(OrderStatus.CANCELLED, OrderStatus.fromString("CANCELLED"));
    }

    @Test
    void fromString_null이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> OrderStatus.fromString(null));
    }

    @Test
    void fromString_공백이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> OrderStatus.fromString("  "));
    }

    @Test
    void fromString_알수없는값이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> OrderStatus.fromString("UNKNOWN"));
    }
}
