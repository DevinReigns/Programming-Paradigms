package dsl.ast;

import java.util.Objects;

public sealed interface LiteralValue permits LiteralValue.StringLiteral, LiteralValue.IntLiteral {
    Kind kind();

    default String asString() {
        if (this instanceof StringLiteral stringLiteral) {
            return stringLiteral.value();
        }
        throw new IllegalStateException("Value is not a string");
    }

    default int asInt() {
        if (this instanceof IntLiteral intLiteral) {
            return intLiteral.value();
        }
        throw new IllegalStateException("Value is not an integer");
    }

    default String render() {
        return switch (kind()) {
            case STRING -> asString();
            case INTEGER -> Integer.toString(asInt());
        };
    }

    enum Kind {
        STRING,
        INTEGER
    }

    record StringLiteral(String value) implements LiteralValue {
        public StringLiteral {
            Objects.requireNonNull(value, "value");
        }

        @Override
        public Kind kind() {
            return Kind.STRING;
        }
    }

    record IntLiteral(int value) implements LiteralValue {
        @Override
        public Kind kind() {
            return Kind.INTEGER;
        }
    }
}
