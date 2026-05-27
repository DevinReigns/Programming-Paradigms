package dsl.util;

import java.util.Objects;

public final class StringEscaper {
    private StringEscaper() {
    }

    public static String escape(String input) {
        Objects.requireNonNull(input, "input");
        StringBuilder builder = new StringBuilder(input.length());
        for (char c : input.toCharArray()) {
            builder.append(switch (c) {
                case '\\' -> "\\\\";
                case '"' -> "\\\"";
                case '\'' -> "\\'";
                case '\n' -> "\\n";
                case '\r' -> "\\r";
                case '\t' -> "\\t";
                default -> {
                    if (c < 32 || c > 0x7E) {
                        yield String.format("\\u%04x", (int) c);
                    }
                    yield String.valueOf(c);
                }
            });
        }
        return builder.toString();
    }
}
