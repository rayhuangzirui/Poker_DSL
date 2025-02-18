package parser;

import ast.*;
import ast.Node;
import java.util.ArrayList;
import java.util.List;

public class ParseToASTVisitor extends PokerParserBaseVisitor<Node> {
    @Override
    public Program visitProgram(PokerParser.ProgramContext ctx) {
        List<Statement> statements = new ArrayList<>();
        // TODO
//        for (PokerParser.StatementContext s: ctx.statement()) {
//            statements.add(visitStatement(s));
//        }

        return new Program(statements);
    }

}
