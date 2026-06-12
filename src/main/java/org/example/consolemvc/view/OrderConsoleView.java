package org.example.consolemvc.view;

import org.example.consolemvc.model.Order;

import java.io.PrintStream;
import java.util.List;

public class OrderConsoleView implements ConsoleView {

    private final PrintStream out;

    public OrderConsoleView(PrintStream out) {
        this.out = out;
    }

    @Override
    public void showMenu() {
        out.println("=============================");
        out.println("      주문 관리 시스템");
        out.println("=============================");
        out.println("[1] 주문 등록");
        out.println("[2] 주문 목록 조회");
        out.println("[3] 주문 상태 변경");
        out.println("[4] 주문 삭제");
        out.println("[0] 종료");
        out.println("-----------------------------");
        out.print("메뉴 선택: ");
    }

    @Override
    public void showOrders(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            out.println("등록된 주문이 없습니다.");
            return;
        }
        out.println("=============================");
        out.printf("%-12s %-10s %-12s %s%n", "주문ID", "샘플ID", "상태", "수량");
        out.println("-----------------------------");
        for (Order o : orders) {
            out.printf("%-12s %-10s %-12s %d%n",
                    o.getOrderId(), o.getSampleId(), o.getStatus(), o.getQuantity());
        }
        out.println("=============================");
        out.println("총 " + orders.size() + "건");
    }

    @Override
    public void showOrder(Order order) {
        if (order == null) {
            out.println("주문을 찾을 수 없습니다.");
            return;
        }
        out.println("=============================");
        out.println("주문ID   : " + order.getOrderId());
        out.println("샘플ID   : " + order.getSampleId());
        out.println("상태     : " + order.getStatus());
        out.println("수량     : " + order.getQuantity());
        out.println("등록일시 : " + order.getCreatedAt());
        out.println("=============================");
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void showError(String message) {
        out.println("[오류] " + message);
    }

    @Override
    public void showPrompt(String prompt) {
        out.print(prompt);
    }
}
