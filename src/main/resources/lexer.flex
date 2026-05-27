package dsl.gen;

import java.io.Reader;
import java.util.Objects;
import java_cup.runtime.ComplexSymbolFactory;
import java_cup.runtime.Symbol;
import java_cup.runtime.SymbolFactory;
import dsl.util.ParseException;

%%

%public
%class Lexer
%unicode
%cup
%line
%column
%function next_token
%type java_cup.runtime.Symbol
%state TRIPLE_STRING

%{
    private ComplexSymbolFactory symbolFactory = new ComplexSymbolFactory();
    private StringBuilder tripleStringBuilder;
    private int tripleStringStartLine;
    private int tripleStringStartColumn;

    public Lexer(Reader reader, ComplexSymbolFactory sf) {
        this(reader);
        this.symbolFactory = Objects.requireNonNull(sf, "symbolFactory");
    }

    private Symbol symbol(int id) {
        return symbol(id, null);
    }

    private Symbol symbol(int id, Object value) {
        ComplexSymbolFactory.Location left = new ComplexSymbolFactory.Location(yyline + 1, yycolumn + 1);
        ComplexSymbolFactory.Location right = new ComplexSymbolFactory.Location(yyline + 1,
                yycolumn + yylength());
        return symbolFactory.newSymbol(sym.terminalNames[id], id, left, right, value);
    }

    private String decodeString(String text) {
        StringBuilder builder = new StringBuilder(text.length() - 2);
        for (int i = 1; i < text.length() - 1; i++) {
            char c = text.charAt(i);
            if (c == '\\') {
                if (i + 1 >= text.length() - 1) {
                    throw new ParseException("Unterminated escape sequence", yyline + 1, yycolumn + i + 1);
                }
                char next = text.charAt(++i);
                switch (next) {
                    case '\\' -> builder.append('\\');
                    case '"' -> builder.append('"');
                    default -> throw new ParseException("Unsupported escape: \\\\" + next, yyline + 1, yycolumn + i);
                }
            } else {
                builder.append(c);
            }
        }
        return builder.toString();
    }

    private void error(String message) {
        throw new ParseException(message, yyline + 1, yycolumn + 1);
    }
%}

Newline = \r\n|\n|\r
WhiteSpace = [ \t]+
Digit = [0-9]
Integer = {Digit}+
IdentifierStart = [A-Za-z_]
IdentifierPart = [A-Za-z0-9_]
Identifier = {IdentifierStart}{IdentifierPart}*
StringLiteral = \"([^\n\r\"\\]|\\\"|\\\\)*\"
LineComment = "//".*
AnyChar = [^]

%%

<YYINITIAL>{WhiteSpace}  { /* ignore */ }
<YYINITIAL>{Newline}     { /* ignore */ }
<YYINITIAL>{LineComment} { /* ignore */ }

<YYINITIAL>"config"      { return symbol(sym.CONFIG); }
<YYINITIAL>"let"         { return symbol(sym.LET); }
<YYINITIAL>"test"        { return symbol(sym.TEST); }
<YYINITIAL>"expect"      { return symbol(sym.EXPECT); }
<YYINITIAL>"status"      { return symbol(sym.STATUS); }
<YYINITIAL>"header"      { return symbol(sym.HEADER); }
<YYINITIAL>"body"        { return symbol(sym.BODY); }
<YYINITIAL>"contains"    { return symbol(sym.CONTAINS); }
<YYINITIAL>"base_url"    { return symbol(sym.BASE_URL); }
<YYINITIAL>"in"          { return symbol(sym.IN); }
<YYINITIAL>"GET"         { return symbol(sym.GET); }
<YYINITIAL>"POST"        { return symbol(sym.POST); }
<YYINITIAL>"PUT"         { return symbol(sym.PUT); }
<YYINITIAL>"DELETE"      { return symbol(sym.DELETE); }

<YYINITIAL>"="           { return symbol(sym.ASSIGN); }
<YYINITIAL>"{"           { return symbol(sym.LBRACE); }
<YYINITIAL>"}"           { return symbol(sym.RBRACE); }
<YYINITIAL>";"           { return symbol(sym.SEMICOLON); }
<YYINITIAL>".."          { return symbol(sym.RANGE); }

<YYINITIAL>"\"\"\""  {
                        tripleStringBuilder = new StringBuilder();
                        tripleStringStartLine = yyline + 1;
                        tripleStringStartColumn = yycolumn + 1;
                        yybegin(TRIPLE_STRING);
                    }

<YYINITIAL>{Integer}     { return symbol(sym.INTEGER_LITERAL, Integer.valueOf(yytext())); }
<YYINITIAL>{StringLiteral} { return symbol(sym.STRING_LITERAL, decodeString(yytext())); }
<YYINITIAL>{Identifier}  { return symbol(sym.IDENTIFIER, yytext()); }

<YYINITIAL>.         { error("Unexpected character: '" + yytext() + "'"); }
<YYINITIAL><<EOF>>   { return symbol(sym.EOF); }

<TRIPLE_STRING>"\"\"\"" {
                        ComplexSymbolFactory.Location left =
                                new ComplexSymbolFactory.Location(tripleStringStartLine, tripleStringStartColumn);
                        ComplexSymbolFactory.Location right =
                                new ComplexSymbolFactory.Location(yyline + 1, yycolumn + yylength());
                        String value = tripleStringBuilder.toString();
                        yybegin(YYINITIAL);
                        tripleStringBuilder = null;
                        return symbolFactory.newSymbol(
                                sym.terminalNames[sym.MULTILINE_STRING_LITERAL],
                                sym.MULTILINE_STRING_LITERAL,
                                left,
                                right,
                                value);
                    }
<TRIPLE_STRING>{AnyChar} {
                        tripleStringBuilder.append(yytext());
                    }
<TRIPLE_STRING><<EOF>> { error("Unterminated triple-quoted string literal"); }
