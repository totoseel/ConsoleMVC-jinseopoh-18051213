package org.example.consolemvc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SampleTest {

    private Sample validSample() {
        return new Sample("SMP-A1", "실리콘 웨이퍼", "WAFER", "300mm/Grade-A");
    }

    @Test
    void 정상_생성된다() {
        Sample s = validSample();
        assertEquals("SMP-A1", s.getSampleId());
        assertEquals("실리콘 웨이퍼", s.getName());
        assertEquals("WAFER", s.getType());
        assertEquals("300mm/Grade-A", s.getSpec());
    }

    @Test
    void sampleId가_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample(null, "이름", "타입", "스펙"));
    }

    @Test
    void sampleId가_공백이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("  ", "이름", "타입", "스펙"));
    }

    @Test
    void name이_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("SMP-A1", null, "타입", "스펙"));
    }

    @Test
    void name이_공백이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("SMP-A1", "  ", "타입", "스펙"));
    }

    @Test
    void type이_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("SMP-A1", "이름", null, "스펙"));
    }

    @Test
    void type이_공백이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("SMP-A1", "이름", "  ", "스펙"));
    }

    @Test
    void spec이_null이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("SMP-A1", "이름", "타입", null));
    }

    @Test
    void spec이_공백이면_예외() {
        assertThrows(IllegalArgumentException.class,
                () -> new Sample("SMP-A1", "이름", "타입", "  "));
    }

    @Test
    void setName으로_이름을_변경할_수_있다() {
        Sample s = validSample();
        s.setName("갱신 이름");
        assertEquals("갱신 이름", s.getName());
    }

    @Test
    void setName에_null이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> validSample().setName(null));
    }

    @Test
    void setName에_공백이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> validSample().setName("  "));
    }

    @Test
    void setType으로_타입을_변경할_수_있다() {
        Sample s = validSample();
        s.setType("CHIP");
        assertEquals("CHIP", s.getType());
    }

    @Test
    void setType에_null이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> validSample().setType(null));
    }

    @Test
    void setType에_공백이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> validSample().setType("  "));
    }

    @Test
    void setSpec으로_스펙을_변경할_수_있다() {
        Sample s = validSample();
        s.setSpec("200mm/Grade-B");
        assertEquals("200mm/Grade-B", s.getSpec());
    }

    @Test
    void setSpec에_null이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> validSample().setSpec(null));
    }

    @Test
    void setSpec에_공백이면_예외() {
        assertThrows(IllegalArgumentException.class, () -> validSample().setSpec("  "));
    }

    @Test
    void toString이_주요_필드를_포함한다() {
        String str = validSample().toString();
        assertTrue(str.contains("SMP-A1"));
        assertTrue(str.contains("실리콘 웨이퍼"));
        assertTrue(str.contains("WAFER"));
    }
}
