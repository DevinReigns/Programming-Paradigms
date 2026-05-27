package dsl.ast;

import java.util.Objects;

public record LetStatement(String name, LiteralValue value) {
    public LetStatement {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(value, "value");
    }
}
