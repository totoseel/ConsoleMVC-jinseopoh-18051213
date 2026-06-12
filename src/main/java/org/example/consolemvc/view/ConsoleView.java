package org.example.consolemvc.view;

import org.example.consolemvc.model.Order;

import java.util.List;

public interface ConsoleView {
    void showMenu();
    void showOrders(List<Order> orders);
    void showOrder(Order order);
    void showMessage(String message);
    void showError(String message);
    void showPrompt(String prompt);
}
