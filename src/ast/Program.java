package ast;

import java.io.PrintWriter;


public class Program extends Node {
    private final Title title;
    String start = """
            <html>
            <head>
            <style>
            td{font-size:44px;font-family:sans-serif}
            h1{font-size:64px;font-family:sans-serif}
            </style>
            </head>
            <body>
            """;
    String end = """
            </body>
            </html>
            """;

    public Program(Title title) {
        this.title = title;
    }

    public Title getTitle() {
        return title;
    }

    @Override
    public void evaluate(PrintWriter writer) {
        writer.println(start);
        title.evaluate(writer);
        writer.println(end);
    }
}
