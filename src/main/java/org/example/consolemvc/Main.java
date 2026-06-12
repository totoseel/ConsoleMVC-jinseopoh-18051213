package org.example.consolemvc;

import org.example.consolemvc.app.App;
import org.example.consolemvc.controller.OrderController;
import org.example.consolemvc.repository.InMemoryOrderRepository;
import org.example.consolemvc.view.ConsoleView;
import org.example.consolemvc.view.OrderConsoleView;

public class Main {
    public static void main(String[] args) {
        InMemoryOrderRepository repository = new InMemoryOrderRepository();
        ConsoleView view = new OrderConsoleView(System.out);
        OrderController controller = new OrderController(repository, view);
        new App(controller, view, System.in).run();
    }
}
