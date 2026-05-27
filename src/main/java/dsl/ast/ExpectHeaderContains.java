package dsl.ast;

import java.util.Objects;

public record ExpectHeaderContains(String headerName, String expectedSubstring, int line, int column)
        implements Expectation {
    public ExpectHeaderContains {
        Objects.requireNonNull(headerName, "headerName");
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
