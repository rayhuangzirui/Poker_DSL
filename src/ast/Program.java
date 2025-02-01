package ast;

import libs.Node;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;


public class Program extends Node {
    private final Title title;
    private final List<Table> tables;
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

    public Program(Title title, List<Table> tables) {
        this.title = title;
        this.tables = tables;
    }

    public Title getTitle() {
        return title;
    }

    public List<Table> getTables() {
        return tables;
    }

    @Override
    public void evaluate(PrintWriter writer) {
        writer.println(start);
        title.evaluate(writer);
        for (Table t : tables){
            t.evaluate(writer);
        }
        writer.println(end);
    }
}
