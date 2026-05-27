package dsl.ast;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TestCase {
    private final String name;
    private final List<TestStep> steps;
    private final int line;
    private final int column;

    public TestCase(String name, List<TestStep> steps, int line, int column) {
        this.name = Objects.requireNonNull(name, "name");
        this.steps = List.copyOf(new ArrayList<>(Objects.requireNonNull(steps, "steps")));
        this.line = line;
        this.column = column;
    }

    public String name() {
        return name;
    }

    public List<TestStep> steps() {
        return steps;
    }

    public int line() {
        return line;
    }

    public int column() {
        return column;
    }
}
