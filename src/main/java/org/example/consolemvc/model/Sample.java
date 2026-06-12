package org.example.consolemvc.model;

public class Sample {

    private final String sampleId;
    private String name;
    private String type;
    private String spec;

    public Sample(String sampleId, String name, String type, String spec) {
        if (sampleId == null || sampleId.isBlank()) throw new IllegalArgumentException("sampleId는 null이거나 공백일 수 없습니다.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name은 null이거나 공백일 수 없습니다.");
        if (type == null || type.isBlank()) throw new IllegalArgumentException("type은 null이거나 공백일 수 없습니다.");
        if (spec == null || spec.isBlank()) throw new IllegalArgumentException("spec은 null이거나 공백일 수 없습니다.");

        this.sampleId = sampleId;
        this.name = name;
        this.type = type;
        this.spec = spec;
    }

    public String getSampleId() { return sampleId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getSpec() { return spec; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name은 null이거나 공백일 수 없습니다.");
        this.name = name;
    }

    public void setType(String type) {
        if (type == null || type.isBlank()) throw new IllegalArgumentException("type은 null이거나 공백일 수 없습니다.");
        this.type = type;
    }

    public void setSpec(String spec) {
        if (spec == null || spec.isBlank()) throw new IllegalArgumentException("spec은 null이거나 공백일 수 없습니다.");
        this.spec = spec;
    }

    @Override
    public String toString() {
        return "Sample{sampleId='" + sampleId + "', name='" + name +
                "', type='" + type + "', spec='" + spec + "'}";
    }
}
