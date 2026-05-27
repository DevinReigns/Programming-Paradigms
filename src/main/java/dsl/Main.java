package dsl;

import dsl.ast.Program;
import dsl.gen.GenerationException;
import dsl.gen.JavaTestGenerator;
import dsl.gen.Lexer;
import dsl.gen.Parser;
import dsl.util.ParseException;
import java_cup.runtime.ComplexSymbolFactory;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("Usage: java -jar ppAssignment.jar <input.test> <output/GeneratedTests.java>");
            System.exit(1);
        }


        Path input = Paths.get(args[0]);
        Path output = Paths.get(args[1]);

        try {
            Program program = parseProgram(input);
            String generatedSource = new JavaTestGenerator().generate(program);
            if (output.getParent() != null) {
                Files.createDirectories(output.getParent());
            }
            Files.writeString(output, generatedSource, StandardCharsets.UTF_8);
        } catch (ParseException | GenerationException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("I/O error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static Program parseProgram(Path input) throws Exception {
        if (!Files.exists(input)) {
            throw new IOException("Input file not found: " + input);
        }
        ComplexSymbolFactory symbolFactory = new ComplexSymbolFactory();
        try (Reader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8)) {
            Lexer lexer = new Lexer(reader, symbolFactory);
            Parser parser = new Parser(lexer, symbolFactory);
            return (Program) parser.parse().value;
        }
    }
}
