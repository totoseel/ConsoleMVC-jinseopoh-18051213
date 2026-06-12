package org.example.consolemvc.view;

import org.example.consolemvc.model.Order;
import org.example.consolemvc.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderConsoleViewTest {

    private ByteArrayOutputStream buf;
    private OrderConsoleView view;
    private final LocalDateTime NOW = LocalDateTime.of(2026, 6, 12, 9, 0, 0);

    private Order order(String id) {
        return new Order(id, "SMP-A1", OrderStatus.PENDING, 100, NOW);
    }

    @BeforeEach
    void setUp() {
        buf = new ByteArrayOutputStream();
        view = new OrderConsoleView(new PrintStream(buf));
    }

    private String output() {
        return buf.toString();
    }

    @Test
    void showMenu가_메뉴_항목을_출력한다() {
        view.showMenu();
        String out = output();
        assertTrue(out.contains("[1]"));
        assertTrue(out.contains("[2]"));
        assertTrue(out.contains("[3]"));
        assertTrue(out.contains("[4]"));
        assertTrue(out.contains("[0]"));
    }

    @Test
    void showOrders_주문이_있으면_목록을_출력한다() {
        view.showOrders(List.of(order("ORD-001"), order("ORD-002")));
        String out = output();
        assertTrue(out.contains("ORD-001"));
        assertTrue(out.contains("ORD-002"));
        assertTrue(out.contains("총 2건"));
    }

    @Test
    void showOrders_빈_리스트이면_안내_메시지를_출력한다() {
        view.showOrders(Collections.emptyList());
        assertTrue(output().contains("등록된 주문이 없습니다."));
    }

    @Test
    void showOrders_null이면_안내_메시지를_출력한다() {
        view.showOrders(null);
        assertTrue(output().contains("등록된 주문이 없습니다."));
    }

    @Test
    void showOrder가_상세_정보를_출력한다() {
        view.showOrder(order("ORD-001"));
        String out = output();
        assertTrue(out.contains("ORD-001"));
        assertTrue(out.contains("SMP-A1"));
        assertTrue(out.contains("PENDING"));
        assertTrue(out.contains("100"));
    }

    @Test
    void showOrder에_null이면_안내_메시지를_출력한다() {
        view.showOrder(null);
        assertTrue(output().contains("주문을 찾을 수 없습니다."));
    }

    @Test
    void showMessage가_메시지를_출력한다() {
        view.showMessage("테스트 메시지");
        assertTrue(output().contains("테스트 메시지"));
    }

    @Test
    void showError가_오류_접두사와_함께_메시지를_출력한다() {
        view.showError("잘못된 입력");
        assertTrue(output().contains("[오류]"));
        assertTrue(output().contains("잘못된 입력"));
    }

    @Test
    void showPrompt가_줄바꿈_없이_프롬프트를_출력한다() {
        view.showPrompt("주문ID: ");
        assertEquals("주문ID: ", output());
    }
}
