package dsl.ast;

public sealed interface Expectation extends TestStep
        permits ExpectStatus, ExpectStatusRange, ExpectHeaderEquals, ExpectHeaderContains, ExpectBodyContains {
}
