package dsl.ast;

import java.util.Objects;

public record ExpectBodyContains(String expectedSubstring, int line, int column) implements Expectation {
    public ExpectBodyContains {
        Objects.requireNonNull(expectedSubstring, "expectedSubstring");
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
