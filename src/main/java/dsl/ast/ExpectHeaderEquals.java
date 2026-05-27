package dsl.ast;

import java.util.Objects;

public record ExpectHeaderEquals(String headerName, String expectedValue, int line, int column) implements Expectation {
    public ExpectHeaderEquals {
        Objects.requireNonNull(headerName, "headerName");
        Objects.requireNonNull(expectedValue, "expectedValue");
    }

    @Override
    public int line() {
        return line;
    }

    @Override
    public int column() {
        return column;
    }
}
