package dsl.gen;

import dsl.ast.Config;
import dsl.ast.ExpectBodyContains;
import dsl.ast.ExpectHeaderContains;
import dsl.ast.ExpectHeaderEquals;
import dsl.ast.ExpectStatus;
import dsl.ast.ExpectStatusRange;
import dsl.ast.Expectation;
import dsl.ast.Header;
import dsl.ast.HttpMethod;
import dsl.ast.LetStatement;
import dsl.ast.LiteralValue;
import dsl.ast.Program;
import dsl.ast.RequestStep;
import dsl.ast.TestCase;
import dsl.ast.TestStep;
import dsl.util.NameMangler;
import dsl.util.StringEscaper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JavaTestGenerator {
    private static final Pattern PLACEHOLDER = Pattern.compile("\\$([A-Za-z_][A-Za-z0-9_]*)");
    private static final String CLASS_NAME = "GeneratedTests";

    public String generate(Program program) {
        Objects.requireNonNull(program, "program");

        Map<String, LiteralValue> environment = buildEnvironment(program.lets());

        Config config = program.config();
        String baseUrl = substitute(config.baseUrl(), environment, "config base_url");
        List<Header> defaultHeaders = resolveHeaders(config.defaultHeaders(), environment, "config header");

        Set<String> imports = new LinkedHashSet<>();
        imports.add("java.net.URI");
        imports.add("java.net.http.HttpClient");
        imports.add("java.net.http.HttpRequest");
        imports.add("java.net.http.HttpResponse");
        imports.add("java.time.Duration");
        imports.add("java.nio.charset.StandardCharsets");
        imports.add("java.util.LinkedHashMap");
        imports.add("java.util.Map");
        imports.add("org.junit.jupiter.api.Assertions");
        imports.add("org.junit.jupiter.api.BeforeAll");
        imports.add("org.junit.jupiter.api.Test");

        StringBuilder builder = new StringBuilder();
        builder.append("package dsl.generated;\n\n");
        for (String imp : imports) {
            builder.append("import ").append(imp).append(";\n");
        }
        builder.append('\n');

        builder.append("public class ").append(CLASS_NAME).append(" {\n\n");
        builder.append("    private static final String BASE = \"")
                .append(StringEscaper.escape(baseUrl))
                .append("\";\n");
        builder.append("    private static Map<String, String> DEFAULT_HEADERS;\n");
        builder.append("    private static HttpClient client;\n\n");

        builder.append("    @BeforeAll\n");
        builder.append("    static void setup() {\n");
        builder.append("        DEFAULT_HEADERS = new LinkedHashMap<>();\n");
        for (Header header : defaultHeaders) {
            builder.append("        DEFAULT_HEADERS.put(\"")
                    .append(StringEscaper.escape(header.name()))
                    .append("\", \"")
                    .append(StringEscaper.escape(header.value()))
                    .append("\");\n");
        }
        builder.append("        client = HttpClient.newBuilder()\n");
        builder.append("                .connectTimeout(Duration.ofSeconds(5))\n");
        builder.append("                .build();\n");
        builder.append("    }\n\n");

        builder.append("    private static String resolveUrl(String path) {\n");
        builder.append("        if (path.startsWith(\"/\")) {\n");
        builder.append("            return BASE + path;\n");
        builder.append("        }\n");
        builder.append("        return path;\n");
        builder.append("    }\n\n");

        StringBuilder testsBuilder = new StringBuilder();
        int testIndex = 1;
        for (TestCase testCase : program.tests()) {
            String methodName = NameMangler.toMethodName(testCase.name(), testIndex++);
            testsBuilder.append("    @Test\n");
            testsBuilder.append("    void ").append(methodName).append("() throws Exception {\n");
            testsBuilder.append("        HttpResponse<String> response = null;\n");

            for (TestStep step : testCase.steps()) {
                if (step instanceof RequestStep requestStep) {
                    appendRequest(testsBuilder, requestStep, environment, testCase.name());
                } else if (step instanceof Expectation expectation) {
                    appendExpectation(testsBuilder, expectation, environment, testCase.name());
                } else {
                    throw new GenerationException("Unsupported test step type: " + step.getClass().getSimpleName());
                }
            }

            testsBuilder.append("    }\n\n");
        }

        builder.append(testsBuilder);
        builder.append("}\n");
        return builder.toString();
    }

    private Map<String, LiteralValue> buildEnvironment(List<LetStatement> lets) {
        Map<String, LiteralValue> environment = new LinkedHashMap<>();
        for (LetStatement letStatement : lets) {
            if (environment.containsKey(letStatement.name())) {
                throw new GenerationException("Duplicate let binding: " + letStatement.name());
            }
            LiteralValue resolved = resolveLiteral(letStatement, environment);
            environment.put(letStatement.name(), resolved);
        }
        return environment;
    }

    private LiteralValue resolveLiteral(LetStatement letStatement, Map<String, LiteralValue> environment) {
        LiteralValue value = letStatement.value();
        return switch (value.kind()) {
            case STRING -> {
                String substituted = substitute(value.asString(), environment, "let '" + letStatement.name() + "'");
                yield new LiteralValue.StringLiteral(substituted);
            }
            case INTEGER -> value;
        };
    }

    private List<Header> resolveHeaders(List<Header> headers,
                                        Map<String, LiteralValue> environment,
                                        String context) {
        List<Header> resolved = new ArrayList<>();
        for (Header header : headers) {
            String name = substitute(header.name(), environment, context + " name '" + header.name() + "'");
            String value = substitute(header.value(), environment, context + " value for '" + header.name() + "'");
            resolved.add(new Header(name, value));
        }
        return resolved;
    }

    private void appendRequest(StringBuilder builder,
                               RequestStep requestStep,
                               Map<String, LiteralValue> environment,
                               String testName) {
        String contextPrefix = "request in test '" + testName + "'";
        String resolvedPath = substitute(requestStep.path(), environment, contextPrefix + " path");
        List<Header> resolvedHeaders = resolveHeaders(requestStep.headers(), environment, contextPrefix + " header");
        String resolvedBody = requestStep.body()
                .map(body -> substitute(body, environment, contextPrefix + " body"))
                .orElse(null);

        builder.append("        {\n");
        builder.append("            Map<String, String> headers = new LinkedHashMap<>();\n");
        builder.append("            headers.putAll(DEFAULT_HEADERS);\n");
        for (Header header : resolvedHeaders) {
            builder.append("            headers.put(\"")
                    .append(StringEscaper.escape(header.name()))
                    .append("\", \"")
                    .append(StringEscaper.escape(header.value()))
                    .append("\");\n");
        }
        builder.append("            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()\n");
        builder.append("                    .uri(URI.create(resolveUrl(\"")
                .append(StringEscaper.escape(resolvedPath))
                .append("\")))\n");
        builder.append("                    .timeout(Duration.ofSeconds(10));\n");
        builder.append("            headers.forEach(requestBuilder::header);\n");

        switch (requestStep.method()) {
            case GET -> builder.append("            requestBuilder.GET();\n");
            case DELETE -> builder.append("            requestBuilder.DELETE();\n");
            case POST -> {
                if (resolvedBody != null) {
                    builder.append("            requestBuilder.POST(HttpRequest.BodyPublishers.ofString(\"")
                            .append(StringEscaper.escape(resolvedBody))
                            .append("\"));\n");
                } else {
                    builder.append("            requestBuilder.POST(HttpRequest.BodyPublishers.noBody());\n");
                }
            }
            case PUT -> {
                if (resolvedBody != null) {
                    builder.append("            requestBuilder.PUT(HttpRequest.BodyPublishers.ofString(\"")
                            .append(StringEscaper.escape(resolvedBody))
                            .append("\"));\n");
                } else {
                    builder.append("            requestBuilder.PUT(HttpRequest.BodyPublishers.noBody());\n");
                }
            }
        }

        builder.append("            response = client.send(requestBuilder.build(), "
                + "HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));\n");
        builder.append("        }\n\n");
    }

    private void appendExpectation(StringBuilder builder,
                                   Expectation expectation,
                                   Map<String, LiteralValue> environment,
                                   String testName) {
        String testLabel = "test '" + testName + "'";
        if (expectation instanceof ExpectStatus expectStatus) {
            String message = "Expected status " + expectStatus.expectedStatus() + " in " + testLabel;
            builder.append("        Assertions.assertEquals(")
                    .append(expectStatus.expectedStatus())
                    .append(", response.statusCode(), \"")
                    .append(StringEscaper.escape(message))
                    .append("\");\n");
            builder.append('\n');
        } else if (expectation instanceof ExpectStatusRange expectStatusRange) {
            String message = "Expected status in range " + expectStatusRange.lowerInclusive()
                    + ".." + expectStatusRange.upperInclusive() + " in " + testLabel;
            builder.append("        Assertions.assertTrue(")
                    .append("response.statusCode() >= ")
                    .append(expectStatusRange.lowerInclusive())
                    .append(" && response.statusCode() <= ")
                    .append(expectStatusRange.upperInclusive())
                    .append(", \"")
                    .append(StringEscaper.escape(message))
                    .append("\");\n");
            builder.append('\n');
        } else if (expectation instanceof ExpectHeaderEquals expectHeaderEquals) {
            String headerName = substitute(expectHeaderEquals.headerName(), environment,
                    "expect header name in " + testLabel);
            String expectedValue = substitute(expectHeaderEquals.expectedValue(), environment,
                    "expect header value for '" + expectHeaderEquals.headerName() + "' in " + testLabel);
            String message = "Expected header '" + headerName + "' to equal '" + expectedValue + "' in " + testLabel;
            builder.append("        {\n");
            builder.append("            String headerValue = response.headers().firstValue(\"")
                    .append(StringEscaper.escape(headerName))
                    .append("\").orElse(null);\n");
            builder.append("            Assertions.assertEquals(\"")
                    .append(StringEscaper.escape(expectedValue))
                    .append("\", headerValue, \"")
                    .append(StringEscaper.escape(message))
                    .append("\");\n");
            builder.append("        }\n\n");
        } else if (expectation instanceof ExpectHeaderContains expectHeaderContains) {
            String headerName = substitute(expectHeaderContains.headerName(), environment,
                    "expect header name in " + testLabel);
            String expectedSubstring = substitute(expectHeaderContains.expectedSubstring(), environment,
                    "expect header value for '" + expectHeaderContains.headerName() + "' in " + testLabel);
            String message = "Expected header '" + headerName + "' to contain '" + expectedSubstring + "' in " + testLabel;
            builder.append("        {\n");
            builder.append("            String headerValue = response.headers().firstValue(\"")
                    .append(StringEscaper.escape(headerName))
                    .append("\").orElse(\"\");\n");
            builder.append("            Assertions.assertTrue(headerValue.contains(\"")
                    .append(StringEscaper.escape(expectedSubstring))
                    .append("\"), \"")
                    .append(StringEscaper.escape(message))
                    .append("\");\n");
            builder.append("        }\n\n");
        } else if (expectation instanceof ExpectBodyContains expectBodyContains) {
            String expectedSubstring = substitute(expectBodyContains.expectedSubstring(), environment,
                    "expect body value in " + testLabel);
            String message = "Expected body to contain '" + expectedSubstring + "' in " + testLabel;
            builder.append("        Assertions.assertTrue(response.body().contains(\"")
                    .append(StringEscaper.escape(expectedSubstring))
                    .append("\"), \"")
                    .append(StringEscaper.escape(message))
                    .append("\");\n");
            builder.append('\n');
        } else {
            throw new GenerationException("Unsupported expectation type: " + expectation.getClass().getSimpleName());
        }
    }

    private String substitute(String template,
                              Map<String, LiteralValue> environment,
                              String context) {
        if (template == null || template.isEmpty()) {
            return template;
        }

        Matcher matcher = PLACEHOLDER.matcher(template);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            LiteralValue value = environment.get(key);
            if (value == null) {
                throw new GenerationException("Unknown variable '" + key + "' in " + context);
            }
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(value.render()));
        }
        matcher.appendTail(buffer);
        return buffer.toString();
    }
}
