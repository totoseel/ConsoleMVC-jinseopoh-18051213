package org.example.consolemvc.app;

import org.example.consolemvc.controller.OrderController;
import org.example.consolemvc.view.ConsoleView;

import java.io.InputStream;
import java.util.Scanner;

public class App {

    private final OrderController controller;
    private final ConsoleView view;
    private final Scanner scanner;

    public App(OrderController controller, ConsoleView view, InputStream in) {
        this.controller = controller;
        this.view = view;
        this.scanner = new Scanner(in);
    }

    public void run() {
        view.showMenu();
        while (scanner.hasNextLine()) {
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> handleCreate();
                case "2" -> controller.listOrders();
                case "3" -> handleUpdateStatus();
                case "4" -> handleDelete();
                case "0" -> {
                    view.showMessage("종료합니다.");
                    return;
                }
                default -> view.showError("올바른 메뉴 번호를 입력해 주세요: " + choice);
            }
            view.showMenu();
        }
    }

    private void handleCreate() {
        String orderId = readLine("주문ID: ");
        if (orderId == null || orderId.isBlank()) {
            view.showError("orderId는 null이거나 공백일 수 없습니다.");
            return;
        }
        String sampleId = readLine("샘플ID: ");
        int quantity;
        try {
            quantity = Integer.parseInt(readLine("수량: "));
        } catch (NumberFormatException e) {
            view.showError("수량은 숫자로 입력해 주세요.");
            return;
        }
        controller.createOrder(orderId, sampleId, quantity);
    }

    private void handleUpdateStatus() {
        String orderId = readLine("주문ID: ");
        String status = readLine("새 상태 (PENDING/IN_PROGRESS/COMPLETED/CANCELLED): ");
        controller.updateStatus(orderId, status);
    }

    private void handleDelete() {
        String orderId = readLine("주문ID: ");
        controller.deleteOrder(orderId);
    }

    private String readLine(String prompt) {
        view.showPrompt(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }
}
