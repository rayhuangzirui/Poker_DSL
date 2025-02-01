package parser;

import ast.*;
import libs.Node;

import java.util.ArrayList;
import java.util.List;

public class ParseToASTVisitor extends PokerParserBaseVisitor<Node> {
    @Override
    public Program visitProgram(PokerParser.ProgramContext ctx) {
        Title title = visitTitle(ctx.title());
        List<Table> tables = new ArrayList<>();
        for (PokerParser.TableContext table : ctx.table()) {
            tables.add(visitTable(table));
        }
        return new Program(title, tables);
    }

    @Override
    public Title visitTitle(PokerParser.TitleContext ctx) {
        return new Title(ctx.TEXT().getText());
    }

    @Override
    public Table visitTable(PokerParser.TableContext ctx) {
        List<Row> rows = new ArrayList<>();
        rows.add(visitBoldrow(ctx.boldrow()));

        for (PokerParser.RowContext row : ctx.row()) {
            rows.add(visitRow(row));
        }
        return new Table(rows);
    }

    @Override
    public BoldRow visitBoldrow(PokerParser.BoldrowContext ctx) {
        return new BoldRow(visitRow(ctx.row()).getItems());
    }

    @Override
    public Row visitRow(PokerParser.RowContext ctx) {
        List<String> items = new ArrayList<>();
        for (PokerParser.ItemContext item : ctx.item()) {
            items.add(item.TEXT().getText());
        }
        return new Row(items);
    }
}
