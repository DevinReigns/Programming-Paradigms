package dsl.util;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public final class NameMangler {
    private static final Set<String> JAVA_KEYWORDS = Set.of(
            "abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class",
            "const", "continue", "default", "do", "double", "else", "enum", "extends", "final",
            "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int",
            "interface", "long", "native", "new", "package", "private", "protected", "public",
            "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this",
            "throw", "throws", "transient", "try", "void", "volatile", "while", "record", "yield",
            "module", "open", "opens", "exports", "requires", "uses", "provides", "var", "null",
            "true", "false"
    );

    private NameMangler() {
    }

    public static String toJavaField(String identifier) {
        Objects.requireNonNull(identifier, "identifier");
        String candidate = identifier;
        if (JAVA_KEYWORDS.contains(candidate)) {
            candidate = candidate + "_value";
        }
        return candidate;
    }

    public static String toMethodName(String description, int index) {
        Objects.requireNonNull(description, "description");
        StringBuilder builder = new StringBuilder();
        builder.append("test_").append(index).append('_');
        for (char c : description.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                builder.append(Character.toLowerCase(c));
            } else if (Character.isWhitespace(c) || c == '-' || c == ':') {
                builder.append('_');
            }
        }
        String result = builder.toString().replaceAll("_+", "_");
        if (result.endsWith("_")) {
            result = result.substring(0, result.length() - 1);
        }
        if (JAVA_KEYWORDS.contains(result)) {
            result = result + "_test";
        }
        return result.toLowerCase(Locale.ROOT);
    }
}
