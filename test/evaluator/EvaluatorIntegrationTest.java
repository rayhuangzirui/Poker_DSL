package evaluator;

import ast.Program;
import ast.Statement;
import ast.createGame.CreateGame;
import ast.createHand.CreateHand;
import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import ast.report.Report;
import ast.simulateGames.SimulateGames;
import ast.simulateHand.SimulateHands;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EvaluatorIntegrationTest {
    // capture output to verify report output
    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    @BeforeEach
    public void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    /**
     * Test creating a player and game without any simulation.
     * Since no simulation is run, the report should indicate that there are no simulated game results.
     */
    @Test
    public void testGameCreationAndReportWithoutSimulation() {
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("attr1", 1));
        CreatePlayer createPlayer = new CreatePlayer("Alice", attributes);
        // create a game "TestGame" with Alice and a starting balance of 1000.
        CreateGame createGame = new CreateGame("TestGame", Arrays.asList("Alice"), Arrays.asList(1000));
        // report on the game, since we haven't simulated, expect a "no simulated game results" message.
        Report report = new Report("TestGame");

        List<Statement> statements = Arrays.asList(createPlayer, createGame, report);
        Program program = new Program(statements);

        IEvaluator evaluator = new Evaluator();
        evaluator.evaluate(program);

        String output = outContent.toString();
        // expect the report to indicate that there are no simulation results
        Assertions.assertTrue(output.contains("No simulated game results for: " + createGame.getGameName()),
                "Expected report output to indicate no simulation results. Output was: " + output);
    }

    /**
     * Test game simulation and reporting.
     * Here we create a game, simulate one game, and then report.
     */
    @Test
    public void testGameSimulationAndReport() {
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("attr1", 1));
        CreatePlayer createPlayer = new CreatePlayer("Alice", attributes);
        CreateGame createGame = new CreateGame("TestGameSim", Arrays.asList("Alice"), Arrays.asList(1000));
        // simulate one game for "TestGameSim"
        SimulateGames simulateGames = new SimulateGames("TestGameSim", 1);
        Report report = new Report("TestGameSim");

        List<ast.Statement> statements = Arrays.asList(createPlayer, createGame, simulateGames, report);
        Program program = new Program(statements);

        IEvaluator evaluator = new Evaluator();
        evaluator.evaluate(program);

        String output = outContent.toString();
        // expect the report to include a win rate in output
        Assertions.assertTrue(output.contains("Win rate:"),
                "Expected report output to include 'TestGameSim'. Output was: " + output);
    }

    /**
     * Test hand simulation and reporting.
     * This test creates a hand (without extra configuration), simulates one hand,
     * and then produces a report.
     */
    @Test
    public void testHandSimulationAndReport() {
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("attr1", 1));
        CreatePlayer createPlayer = new CreatePlayer("Alice", attributes);
        // create a hand "TestHand" for player "Alice"
        CreateHand createHand = new CreateHand("TestHand", Arrays.asList("Alice"), Arrays.asList(1000));
        // simulate one hand for "TestHand"
        SimulateHands simulateHands = new SimulateHands("TestHand", 1);
        Report report = new Report("TestHand");

        List<ast.Statement> statements = Arrays.asList(createPlayer, createHand, simulateHands, report);
        Program program = new Program(statements);

        IEvaluator evaluator = new Evaluator();
        evaluator.evaluate(program);

        String output = outContent.toString();
        // expect the report to mention winrate
        Assertions.assertTrue(output.contains("Win rate:"),
                "Expected report output to include 'TestHand'. Output was: " + output);
    }
}
