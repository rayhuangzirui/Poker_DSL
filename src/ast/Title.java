package ast;

import libs.Node;

import java.io.PrintWriter;

public class Title extends Node{
    private final String title;

    public Title(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public void evaluate(PrintWriter writer) {
        writer.println("<h1>" + title+"</h1>");
    }
}
