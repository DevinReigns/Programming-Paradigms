package dsl.ast;

public record ExpectStatusRange(int lowerInclusive, int upperInclusive, int line, int column) implements Expectation {
    public ExpectStatusRange {
        if (lowerInclusive > upperInclusive) {
            throw new IllegalArgumentException("Status range lower bound must be <= upper bound");
        }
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
