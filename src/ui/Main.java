package ui;

import ast.Node;
import ast.Program;
import evaluator.Evaluator;
import evaluator.IEvaluator;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import parser.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    protected static String executeDSL(String inputFileName) throws IOException {
        if (inputFileName == null) {
            throw new IllegalArgumentException("Input file name cannot be null");
        }
        if (!inputFileName.endsWith(".txt")) {
            System.err.println("Warning: input text file does not end with .txt: " + inputFileName);
        }
        String input = new String(Files.readAllBytes(
                Paths.get("test/resources/" + inputFileName)));
        PokerLexer lexer = new PokerLexer(CharStreams.fromString(input)); // string -> tokens
        CommonTokenStream tokens = new CommonTokenStream(lexer); // token -> token stream
        PokerParser parser = new PokerParser(tokens); // token -> parse tree
        ParseToASTVisitor astVisitor = new ParseToASTVisitor(); // parse tree -> AST
        Program program = (Program) parser.program().accept(astVisitor);
        tokens.fill();

        IEvaluator evaluator = new Evaluator();
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        evaluator.evaluate(program);
        System.setOut(originalOut);
        String output = outContent.toString();
        return output;
    }

    public static void main(String[] args) throws IOException {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Please enter the file name");
        String fileName = scanner.nextLine();
        System.out.println("Executing: " + fileName + "\n");
        scanner.close();

        String output = executeDSL(fileName);
        System.out.println(output);
    }
}
