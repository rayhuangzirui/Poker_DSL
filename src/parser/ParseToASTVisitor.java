package parser;

import ast.*;
import ast.Node;

public class ParseToASTVisitor extends PokerParserBaseVisitor<Node> {
    @Override
    public Program visitProgram(PokerParser.ProgramContext ctx) {
        Title title = visitTitle(ctx.title());
        return new Program(title);
    }

    @Override
    public Title visitTitle(PokerParser.TitleContext ctx) {
        return new Title(ctx.TEXT().getText());
    }
}
