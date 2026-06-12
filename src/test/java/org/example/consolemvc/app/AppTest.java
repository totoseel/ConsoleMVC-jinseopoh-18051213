package org.example.consolemvc.app;

import org.example.consolemvc.controller.OrderController;
import org.example.consolemvc.repository.InMemoryOrderRepository;
import org.example.consolemvc.view.ConsoleView;
import org.example.consolemvc.view.OrderConsoleView;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    private App buildApp(String inputLines, ByteArrayOutputStream out) {
        byte[] bytes = inputLines.getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream in = new ByteArrayInputStream(bytes);
        PrintStream ps = new PrintStream(out);
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        ConsoleView view = new OrderConsoleView(ps);
        OrderController controller = new OrderController(repo, view);
        return new App(controller, view, in);
    }

    private String run(String input) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        buildApp(input, out).run();
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    void 메뉴_0_입력하면_종료된다() {
        String output = run("0\n");
        assertTrue(output.contains("종료"));
    }

    @Test
    void 주문_등록_후_목록에_나타난다() {
        String output = run("1\nORD-001\nSMP-A1\n100\n2\n0\n");
        assertTrue(output.contains("ORD-001"));
    }

    @Test
    void 주문_상태_변경이_동작한다() {
        String output = run("1\nORD-001\nSMP-A1\n100\n3\nORD-001\nCOMPLETED\n0\n");
        assertTrue(output.contains("COMPLETED"));
    }

    @Test
    void 주문_삭제가_동작한다() {
        String output = run("1\nORD-001\nSMP-A1\n100\n4\nORD-001\n0\n");
        assertTrue(output.contains("삭제"));
    }

    @Test
    void 잘못된_메뉴_번호이면_오류_메시지() {
        String output = run("9\n0\n");
        assertTrue(output.contains("[오류]"));
    }

    @Test
    void 수량에_숫자가_아닌_값을_입력하면_오류() {
        String output = run("1\nORD-001\nSMP-A1\nabc\n0\n");
        assertTrue(output.contains("[오류]"));
    }

    @Test
    void 주문_등록시_빈_orderId이면_오류() {
        String output = run("1\n \nSMP-A1\n100\n0\n");
        assertTrue(output.contains("[오류]"));
    }

    @Test
    void 주문_상태변경시_빈_orderId이면_오류() {
        String output = run("3\n \nCOMPLETED\n0\n");
        assertTrue(output.contains("[오류]"));
    }

    @Test
    void 주문_삭제시_빈_orderId이면_오류() {
        String output = run("4\n \n0\n");
        assertTrue(output.contains("[오류]"));
    }

    @Test
    void 입력_스트림이_EOF이면_정상_종료된다() {
        String output = run("");
        assertNotNull(output);
    }

    @Test
    void 메뉴_1_선택_후_EOF이면_readLine이_빈문자열_반환() {
        String output = run("1\n");
        assertTrue(output.contains("[오류]"));
    }
}
