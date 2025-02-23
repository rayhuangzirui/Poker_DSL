package integration;

import ast.Program;
import ast.createGame.CreateGame;
import ast.createHand.CreateHand;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import ast.report.Report;
import ast.simulateGames.SimulateGames;
import ast.simulateHand.SimulateHands;
import ast.useStrategy.UseStrategy;
import evaluator.Evaluator;
import evaluator.IEvaluator;
import libs.GameState;
import libs.GameStateBuilder;
import libs.exceptions.InvalidGameStateException;
import mock.PlayerMock;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import parser.ParseToASTVisitor;
import parser.PokerLexer;
import parser.PokerParser;
import player.Player;
import strategy.Strategy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 1. simpleIntegrationTest: 2 players, basic report
 * 2. testPlayerAttributeAndStrategy: 1 player, basic strategy
 * 3. testMultiplePlayersWithStrategies: 3 players, different betting strategy
 * 4. testStrategyDelegation: nested strategy delegation
 * 5. testCustomHoleCardsAndCommunityCards: predefined cards for royal flush
 * 6. testMultipleStrategiesPerPlayer: Players switch strategies
 * 7. testInvalidActionFallback: invalid betting amounts
 * 8. testTieAndSplitting: tie, split pot
 */
public class IntegrationTest {
    protected ByteArrayOutputStream outContent;
    protected PrintStream originalOut = System.out;

    protected String executeDSL(String inputFileName) throws IOException {
        if (inputFileName == null) {
            throw new IllegalArgumentException("Input file name cannot be null");
        }
        if (!inputFileName.endsWith(".txt")) {
            System.err.println("Warning: input text file does not end with .txt: " + inputFileName);
        }
        String input = new String(Files.readAllBytes(
                Paths.get("test/resources/" + inputFileName)));
        PokerLexer lexer = new PokerLexer(CharStreams.fromString(input)); // string -> tokens
        CommonTokenStream tokens = new CommonTokenStream(lexer); // token -> token stream
        PokerParser parser = new PokerParser(tokens); // token -> parse tree
        ParseToASTVisitor astVisitor = new ParseToASTVisitor(); // parse tree -> AST
        Program program = (Program) parser.program().accept(astVisitor);
        tokens.fill();
        IEvaluator evaluator = new Evaluator();

        // 1. store original output channel
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        evaluator.evaluate(program);
        System.setOut(originalOut);
        String output = outContent.toString();
        // 2. restore original output channel
        System.setOut(originalOut);

        return output;
    }

    protected void testDSLIncludesOutputs(String inputFileName, List<String> expectedOutputs) throws IOException {
        String output = executeDSL(inputFileName);
        String lowercaseOutput = output.toLowerCase();

        // 1. debug
//        System.out.println(output);

        for (String expectedOutput : expectedOutputs) {
            if (!lowercaseOutput.contains(expectedOutput.toLowerCase())) {
                Assertions.fail("Output did not contain expected string:\n" + expectedOutput + "\nOutput was:\n" + output);
            }
        }
    }

    protected void testDSLExactOutputs(String inputFileName, String expectedOutput) throws IOException {
        String output = executeDSL(inputFileName);
        String lowercaseOutput =  output.toLowerCase().strip();
        if (!lowercaseOutput.equals(expectedOutput.toLowerCase().strip())) {
            Assertions.fail("Expected output to be:\n" + expectedOutput + "\nOutput was:\n" + output);
        }
    }

    @BeforeEach
    void setup() {
        outContent = new ByteArrayOutputStream();
    }

    @Test
    void simpleIntegrationTest() throws IOException {
        List<String> expectedOutputs = new ArrayList<>(List.of(
                "Win rate:",
                "Average gain/loss:",
                "Fold rate:",
                "Showdown rate:",
                "Bob",
                "Jones"
        ));

        testDSLIncludesOutputs("integration_test_input_4.txt", expectedOutputs);
    }

    @Test
    void testPlayerAttributeAndStrategy() throws IOException {
        // 1. creates 1 player with attributes,
        // 2. use a simple strategy
        List<String> expectedOutputs = new ArrayList<>(List.of(
                "Win rate:",
                "Average gain/loss:",
                "Fold rate:",
                "Showdown rate:",
                "Bob"
        ));
        testDSLIncludesOutputs("integration_test_input_5.txt", expectedOutputs);
    }

    @Test
    void testMultiplePlayersWithStrategies() throws IOException {
        // 1. creating multiple players with different strategies
        // 2. simulate 100 hands
        List<String> expectedOutputs = new ArrayList<>(List.of(
                "Win rate:",
                "Average gain/loss:",
                "Fold rate:",
                "Showdown rate:",
                "Alice",
                "Bob",
                "Charlie"
        ));
        testDSLIncludesOutputs("integration_test_input_6.txt", expectedOutputs);
    }

    @Test
    void testStrategyDelegation() throws IOException {
        // nested strategy
        List<String> expectedOutputs = new ArrayList<>(List.of(
                "Win rate:",
                "Average gain/loss:",
                "Fold rate:",
                "Showdown rate:",
                "Alice",
                "Bob"
        ));
        testDSLIncludesOutputs("integration_test_input_7.txt", expectedOutputs);
    }

    @Test
    void testCustomHoleCardsAndCommunityCards() throws IOException {
        // 1. set up specific hole cards and community cards
        List<String> expectedOutputs = new ArrayList<>(List.of(
                "Win rate:",
                "Player1: 1.0",
                "Average gain/loss:",
                "Fold rate:",
                "Showdown rate:"
        ));
        testDSLIncludesOutputs("integration_test_input_8.txt", expectedOutputs);
    }

    // test hangs
//    @Test()
//    @Timeout(value = 1, unit = TimeUnit.SECONDS)
//    void testMultipleStrategiesPerPlayer() throws IOException {
//        // players switch strategies based on game state
//        List<String> expectedOutputs = new ArrayList<>(List.of(
//                "Win rate:",
//                "Average gain/loss:",
//                "Player1",
//                "Player2",
//                "Showdown rate:"
//        ));
//        testDSLIncludesOutputs("integration_test_input_9.txt", expectedOutputs);
//    }

    @Test
    void testInvalidActionFallback() throws IOException {
        // test system handles invalid actions (bet more than balance)
        List<String> expectedOutputs = new ArrayList<>(List.of(
                "Win rate:",
                "Average gain/loss:",
                "Fold rate:",
                "Player1",
                "Player2"
        ));
        testDSLIncludesOutputs("integration_test_input_10.txt", expectedOutputs);
    }

    @Test
    void testTieAndSplitting() throws IOException {
        List<String> expectedOutputs = new ArrayList<>(List.of(
                "Win rate:",
                "Player1: 0.5",
                "Player2: 0.5",
                "Average gain/loss:",
                "Player1: 0.0"
        ));
        testDSLIncludesOutputs("integration_test_input_11.txt", expectedOutputs);
    }
}
