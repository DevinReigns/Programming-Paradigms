package dsl.ast;

public sealed interface TestStep permits RequestStep, Expectation {
    int line();

    int column();
}
