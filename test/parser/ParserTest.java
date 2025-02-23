package parser;

import ast.Program;
import ast.createGame.CreateGame;
import ast.createHand.CreateHand;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import ast.report.Report;
import ast.simulateGames.SimulateGames;
import ast.simulateHand.SimulateHands;
import ast.useStrategy.UseStrategy;
import libs.GameState;
import libs.GameStateBuilder;
import libs.exceptions.InvalidGameStateException;
import mock.PlayerMock;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.junit.jupiter.api.Test;
import player.Player;
import strategy.Strategy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {
    @Test
    void testCreatePlayerAndUseStrategy() throws InvalidGameStateException, IOException {
        // 1. test input string
        String input = new String(Files.readAllBytes(
                Paths.get("test/resources/integration_test_input_1.txt")));

        // string -> tokens
        PokerLexer lexer = new PokerLexer(CharStreams.fromString(input));
        // token -> token stream
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        // token -> parse tree
        PokerParser parser = new PokerParser(tokens);
        // parse tree -> AST (program node with statement node)
        ParseToASTVisitor visitor = new ParseToASTVisitor();
        tokens.fill();
        for (Token token : tokens.getTokens()) {
            System.out.println(token.getText() + " -> " + PokerParser.VOCABULARY.getSymbolicName(token.getType()));
        }
        Program program = (Program) parser.program().accept(visitor);

        // 1. assert statements
        assertEquals(3, program.getStatements().size());
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(0));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(1));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(2));

        // 2. create player from AST
        CreatePlayer createPlayerStmt = (CreatePlayer) program.getStatements().get(0);
        Player player = new Player(createPlayerStmt);

        // 3. create strategy
        CreateStrategy createStrategyStmt = (CreateStrategy) program.getStatements().get(1);
        Strategy strategy = new Strategy(createStrategyStmt);
        player.assignStrategy(strategy);

        // 4. test player attributes
        assertEquals("Alex", player.getName());
        assertEquals(10, player.getAttribute("aggressiveness"));
        assertEquals(5, player.getAttribute("patience"));
        assertNotNull(player.strategy);

        GameStateBuilder gsBuilder = new GameStateBuilder();
        gsBuilder.setPlayers(new PlayerMock[]{new PlayerMock()});
        gsBuilder.setBalances(new float[]{100});
        GameState gameState = gsBuilder.build();

        // 5. verify strategy returns an action
        assertNotNull(player.decideAction(gameState, 0));
    }

    @Test
    void testCreateGameAndCreateHand() throws InvalidGameStateException, IOException {
        // 1. test input string
        String input = new String(Files.readAllBytes(
                Paths.get("test/resources/integration_test_input_2.txt")));

        // string -> tokens
        PokerLexer lexer = new PokerLexer(CharStreams.fromString(input));
        // token -> token stream
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        // token -> parse tree
        PokerParser parser = new PokerParser(tokens);
        // parse tree -> AST (program node with statement node)
        ParseToASTVisitor visitor = new ParseToASTVisitor();
        Program program = (Program) parser.program().accept(visitor);

        tokens.fill();
//        for (Token token : tokens.getTokens()) {
//            System.out.println(token.getText() + " -> " + PokerParser.VOCABULARY.getSymbolicName(token.getType()));
//        }

        // 1. assert statements
        assertEquals(8, program.getStatements().size());
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(0));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(1));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(2));
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(3));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(4));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(5));
        assertInstanceOf(CreateGame.class, program.getStatements().get(6));
        assertInstanceOf(CreateHand.class, program.getStatements().get(7));
    }

    @Test
    void testSimulateGameAndSimulateHandAndReport() throws InvalidGameStateException, IOException {
        // 1. test input string
        String input = new String(Files.readAllBytes(
                Paths.get("test/resources/integration_test_input_3.txt")));

        // string -> tokens
        PokerLexer lexer = new PokerLexer(CharStreams.fromString(input));
        // token -> token stream
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        // token -> parse tree
        PokerParser parser = new PokerParser(tokens);
        // parse tree -> AST (program node with statement node)
        ParseToASTVisitor visitor = new ParseToASTVisitor();
        Program program = (Program) parser.program().accept(visitor);

        tokens.fill();
        for (Token token : tokens.getTokens()) {
            System.out.println(token.getText() + " -> " + PokerParser.VOCABULARY.getSymbolicName(token.getType()));
        }

        // 1. assert statements
        assertEquals(12, program.getStatements().size());
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(0));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(1));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(2));
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(3));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(4));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(5));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(6));
        assertInstanceOf(CreateGame.class, program.getStatements().get(7));
        assertInstanceOf(CreateHand.class, program.getStatements().get(8));
        assertInstanceOf(SimulateGames.class, program.getStatements().get(9));
        assertInstanceOf(SimulateHands.class, program.getStatements().get(10));
        assertInstanceOf(Report.class, program.getStatements().get(11));
    }

    @Test
    void testMultiPlayerGame() throws InvalidGameStateException, IOException {
        // 1. test input string
        String input = new String(Files.readAllBytes(
                Paths.get("test/resources/integration_test_input_6.txt")));

        // string -> tokens
        PokerLexer lexer = new PokerLexer(CharStreams.fromString(input));
        // token -> token stream
        CommonTokenStream tokens = new CommonTokenStream(lexer);

        // token -> parse tree
        PokerParser parser = new PokerParser(tokens);
        // parse tree -> AST (program node with statement node)
        ParseToASTVisitor visitor = new ParseToASTVisitor();
        tokens.fill();
        for (Token token : tokens.getTokens()) {
            System.out.println(token.getText() + " -> " + PokerParser.VOCABULARY.getSymbolicName(token.getType()));
        }
        Program program = (Program) parser.program().accept(visitor);


        // 1. assert statements
        assertEquals(11, program.getStatements().size());
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(0));
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(1));
        assertInstanceOf(CreatePlayer.class, program.getStatements().get(2));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(3));
        assertInstanceOf(CreateStrategy.class, program.getStatements().get(4));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(5));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(6));
        assertInstanceOf(UseStrategy.class, program.getStatements().get(7));
        assertInstanceOf(CreateHand.class, program.getStatements().get(8));
        assertInstanceOf(SimulateHands.class, program.getStatements().get(9));
        assertInstanceOf(Report.class, program.getStatements().get(10));
    }
}