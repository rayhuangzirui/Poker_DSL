package ast;

import libs.Node;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class Row extends Node{
    private final List<String> items;

    public Row(List<String> items) {
        this.items = items;
    }

    public List<String> getItems() {
        return items;
    }

    @Override
    public void evaluate(PrintWriter writer) {
        writer.println("\t<tr>");
        for (String s : items){
            writer.println("\t\t<td bgcolor=white>"+s + "</td>");
        }
        writer.println("\t</tr>");
    }
}
