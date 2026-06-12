package org.example.consolemvc.controller;

import org.example.consolemvc.model.Order;
import org.example.consolemvc.model.OrderStatus;
import org.example.consolemvc.repository.InMemoryOrderRepository;
import org.example.consolemvc.view.ConsoleView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderControllerTest {

    private InMemoryOrderRepository repo;
    private CapturingView view;
    private OrderController controller;
    private final LocalDateTime NOW = LocalDateTime.of(2026, 6, 12, 9, 0, 0);

    static class CapturingView implements ConsoleView {
        String lastMessage;
        String lastError;
        List<Order> lastOrders;
        Order lastOrder;

        @Override public void showMenu() {}
        @Override public void showOrders(List<Order> orders) { lastOrders = orders; }
        @Override public void showOrder(Order order) { lastOrder = order; }
        @Override public void showMessage(String message) { lastMessage = message; }
        @Override public void showError(String message) { lastError = message; }
        @Override public void showPrompt(String prompt) {}
    }

    @BeforeEach
    void setUp() {
        repo = new InMemoryOrderRepository();
        view = new CapturingView();
        controller = new OrderController(repo, view);
    }

    @Test
    void createOrder_정상_등록되고_성공_메시지() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        assertEquals(1, repo.findAll().size());
        assertTrue(view.lastMessage.contains("ORD-001"));
    }

    @Test
    void createOrder_orderId가_null이면_오류() {
        controller.createOrder(null, "SMP-A1", 100);
        assertNotNull(view.lastError);
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void createOrder_orderId가_공백이면_오류() {
        controller.createOrder("  ", "SMP-A1", 100);
        assertNotNull(view.lastError);
    }

    @Test
    void createOrder_sampleId가_null이면_오류() {
        controller.createOrder("ORD-001", null, 100);
        assertNotNull(view.lastError);
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void createOrder_sampleId가_공백이면_오류() {
        controller.createOrder("ORD-001", "  ", 100);
        assertNotNull(view.lastError);
    }

    @Test
    void createOrder_quantity가_0이면_오류() {
        controller.createOrder("ORD-001", "SMP-A1", 0);
        assertNotNull(view.lastError);
        assertTrue(repo.findAll().isEmpty());
    }

    @Test
    void createOrder_quantity가_음수이면_오류() {
        controller.createOrder("ORD-001", "SMP-A1", -10);
        assertNotNull(view.lastError);
    }

    @Test
    void createOrder_중복_orderId이면_오류() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.createOrder("ORD-001", "SMP-B2", 200);
        assertEquals(1, repo.findAll().size());
        assertTrue(view.lastError.contains("ORD-001"));
    }

    @Test
    void listOrders_저장된_목록을_view에_전달한다() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.createOrder("ORD-002", "SMP-B2", 200);
        controller.listOrders();
        assertNotNull(view.lastOrders);
        assertEquals(2, view.lastOrders.size());
    }

    @Test
    void listOrders_빈_저장소도_view에_전달한다() {
        controller.listOrders();
        assertNotNull(view.lastOrders);
        assertTrue(view.lastOrders.isEmpty());
    }

    @Test
    void updateStatus_정상_변경되고_성공_메시지() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.updateStatus("ORD-001", "COMPLETED");
        Order order = repo.findById("ORD-001").orElseThrow();
        assertEquals(OrderStatus.COMPLETED, order.getStatus());
        assertTrue(view.lastMessage.contains("COMPLETED"));
    }

    @Test
    void updateStatus_소문자_입력도_정상_처리된다() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.updateStatus("ORD-001", "in_progress");
        assertEquals(OrderStatus.IN_PROGRESS, repo.findById("ORD-001").orElseThrow().getStatus());
    }

    @Test
    void updateStatus_orderId가_null이면_오류() {
        controller.updateStatus(null, "COMPLETED");
        assertNotNull(view.lastError);
    }

    @Test
    void updateStatus_orderId가_공백이면_오류() {
        controller.updateStatus("  ", "COMPLETED");
        assertNotNull(view.lastError);
    }

    @Test
    void updateStatus_statusStr가_null이면_오류() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.updateStatus("ORD-001", null);
        assertNotNull(view.lastError);
    }

    @Test
    void updateStatus_statusStr가_공백이면_오류() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.updateStatus("ORD-001", "  ");
        assertNotNull(view.lastError);
    }

    @Test
    void updateStatus_잘못된_상태값이면_오류() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.updateStatus("ORD-001", "INVALID");
        assertNotNull(view.lastError);
        assertTrue(view.lastError.contains("INVALID"));
    }

    @Test
    void updateStatus_존재하지_않는_주문이면_오류() {
        controller.updateStatus("없는ID", "COMPLETED");
        assertNotNull(view.lastError);
        assertTrue(view.lastError.contains("없는ID"));
    }

    @Test
    void deleteOrder_정상_삭제되고_성공_메시지() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.deleteOrder("ORD-001");
        assertTrue(repo.findById("ORD-001").isEmpty());
        assertTrue(view.lastMessage.contains("ORD-001"));
    }

    @Test
    void deleteOrder_orderId가_null이면_오류() {
        controller.deleteOrder(null);
        assertNotNull(view.lastError);
    }

    @Test
    void deleteOrder_orderId가_공백이면_오류() {
        controller.deleteOrder("  ");
        assertNotNull(view.lastError);
    }

    @Test
    void deleteOrder_존재하지_않는_주문이면_오류() {
        controller.deleteOrder("없는ID");
        assertNotNull(view.lastError);
        assertTrue(view.lastError.contains("없는ID"));
    }

    @Test
    void showOrder_존재하는_주문을_view에_전달한다() {
        controller.createOrder("ORD-001", "SMP-A1", 100);
        controller.showOrder("ORD-001");
        assertNotNull(view.lastOrder);
        assertEquals("ORD-001", view.lastOrder.getOrderId());
    }

    @Test
    void showOrder_존재하지_않으면_null을_view에_전달한다() {
        controller.showOrder("없는ID");
        assertNull(view.lastOrder);
    }

    @Test
    void showOrder_orderId가_null이면_오류() {
        controller.showOrder(null);
        assertNotNull(view.lastError);
    }

    @Test
    void showOrder_orderId가_공백이면_오류() {
        controller.showOrder("  ");
        assertNotNull(view.lastError);
    }
}
