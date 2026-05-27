package dsl.ast;

import dsl.util.ParseException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Program {
    private final Config config;
    private final List<LetStatement> lets;
    private final List<TestCase> tests;

    public Program(Config config, List<LetStatement> lets, List<TestCase> tests) {
        this.config = Objects.requireNonNull(config, "config");
        this.lets = List.copyOf(new ArrayList<>(Objects.requireNonNull(lets, "lets")));
        this.tests = List.copyOf(new ArrayList<>(Objects.requireNonNull(tests, "tests")));
        if (this.tests.isEmpty()) {
            throw new ParseException("Program must contain at least one test", -1, -1);
        }
    }

    public Config config() {
        return config;
    }

    public List<LetStatement> lets() {
        return lets;
    }

    public List<TestCase> tests() {
        return tests;
    }
}
