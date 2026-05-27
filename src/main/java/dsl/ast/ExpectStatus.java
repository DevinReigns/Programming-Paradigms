package dsl.ast;

public record ExpectStatus(int expectedStatus, int line, int column) implements Expectation {
    @Override
    public int line() {
        return line;
    }

    @Override
    public int column() {
        return column;
    }
}
