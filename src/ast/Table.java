package ast;

import libs.Node;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Table extends Node {
    private final List<Row> rows;

    public Table(List<Row> rows) {
        this.rows = rows;
    }

    public List<Row> getRows() {
        return rows;
    }

    @Override
    public void evaluate(PrintWriter writer) {
        writer.println("<table bgcolor=black width=600>");
        for (Row r : rows){
            r.evaluate(writer);
        }
        writer.println("</table>");
    }
}
