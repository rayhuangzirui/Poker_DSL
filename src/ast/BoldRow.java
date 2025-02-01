package ast;

import java.io.PrintWriter;
import java.util.List;

public class BoldRow extends Row {
    public BoldRow(List<String> items) {
        super(items);
    }

    @Override
    public void evaluate(PrintWriter writer) {
        writer.println("\t<tr>");
        for (String s : getItems()){
            writer.println("\t\t<td bgcolor=white><b>"+s + "</b></td>");
        }
        writer.println("\t</tr>");
    }
}
