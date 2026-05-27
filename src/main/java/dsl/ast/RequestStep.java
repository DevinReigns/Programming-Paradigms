package dsl.ast;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class RequestStep implements TestStep {
    private final HttpMethod method;
    private final String path;
    private final List<Header> headers;
    private final String body;
    private final int line;
    private final int column;

    public RequestStep(HttpMethod method, String path, List<Header> headers, String body, int line, int column) {
        this.method = Objects.requireNonNull(method, "method");
        this.path = Objects.requireNonNull(path, "path");
        this.headers = List.copyOf(new ArrayList<>(Objects.requireNonNull(headers, "headers")));
        this.body = body;
        this.line = line;
        this.column = column;
    }

    public HttpMethod method() {
        return method;
    }

    public String path() {
        return path;
    }

    public List<Header> headers() {
        return headers;
    }

    public Optional<String> body() {
        return Optional.ofNullable(body);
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
