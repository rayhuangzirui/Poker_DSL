package parser;

import ast.*;
import libs.Node;

import java.util.ArrayList;
import java.util.List;

public class ParseToASTVisitor extends TinyHTMLParserBaseVisitor<Node> {
    @Override
    public Program visitProgram(TinyHTMLParser.ProgramContext ctx) {
        Title title = visitTitle(ctx.title());
        List<Table> tables = new ArrayList<>();
        for (TinyHTMLParser.TableContext table : ctx.table()) {
            tables.add(visitTable(table));
        }
        return new Program(title, tables);
    }

    @Override
    public Title visitTitle(TinyHTMLParser.TitleContext ctx) {
        return new Title(ctx.TEXT().getText());
    }

    @Override
    public Table visitTable(TinyHTMLParser.TableContext ctx) {
        List<Row> rows = new ArrayList<>();
        rows.add(visitBoldrow(ctx.boldrow()));

        for (TinyHTMLParser.RowContext row : ctx.row()) {
            rows.add(visitRow(row));
        }
        return new Table(rows);
    }

    @Override
    public BoldRow visitBoldrow(TinyHTMLParser.BoldrowContext ctx) {
        return new BoldRow(visitRow(ctx.row()).getItems());
    }

    @Override
    public Row visitRow(TinyHTMLParser.RowContext ctx) {
        List<String> items = new ArrayList<>();
        for (TinyHTMLParser.ItemContext item : ctx.item()) {
            items.add(item.TEXT().getText());
        }
        return new Row(items);
    }
}
