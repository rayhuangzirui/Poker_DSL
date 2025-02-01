package ui;

import libs.Node;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import parser.TinyHTMLLexer;
import parser.TinyHTMLParser;
import parser.ParseToASTVisitor;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Main {
    public static void main(String[] args) throws IOException {
        TinyHTMLLexer lexer = new TinyHTMLLexer(CharStreams.fromFileName("input.thtml"));
        for (Token token : lexer.getAllTokens()) {
            System.out.println(token);
        }
        lexer.reset();
        TokenStream tokens = new CommonTokenStream(lexer);
        System.out.println("Done tokenizing");

        TinyHTMLParser parser = new TinyHTMLParser(tokens);
        ParseToASTVisitor visitor = new ParseToASTVisitor();
        Node parsedProgram = parser.program().accept(visitor);
        System.out.println("Done parsing");

        PrintWriter out = new PrintWriter(new FileWriter("output.html"));
        parsedProgram.evaluate(out);
        out.close();
        System.out.println("Done evaluation");
    }

}
