package evaluator;

import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import ast.createGame.CreateGame;
import ast.report.Report;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PokerEvaluatorVisitorTest {

    @Test
    @DisplayName("Visiting CreatePlayer should add a player to the context")
    public void testVisitCreatePlayer() {
        // create a CreatePlayer AST node.
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("attr1", 1));
        CreatePlayer createPlayer = new CreatePlayer("Alice", attributes);
        EvaluatorContext context = new EvaluatorContext();
        PokerEvaluatorVisitor visitor = new PokerEvaluatorVisitor();

        visitor.visit(createPlayer, context);

        assertNotNull(context.getPlayer("Alice"), "Player 'Alice' should be added to the context.");
    }

    @Test
    @DisplayName("Visiting CreateGame should create a game in the context")
    public void testVisitCreateGame() {
        // add a player because CreateGame depends on an existing player.
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("attr1", 1));
        CreatePlayer createPlayer = new CreatePlayer("Alice", attributes);
        EvaluatorContext context = new EvaluatorContext();
        PokerEvaluatorVisitor visitor = new PokerEvaluatorVisitor();
        visitor.visit(createPlayer, context);

        // create a game with that player.
        CreateGame createGame = new CreateGame("TestGame", Arrays.asList("Alice"), Arrays.asList(1000));
        visitor.visit(createGame, context);

        assertNotNull(context.getGameState("TestGame"), "Game 'TestGame' should be created in the context.");
    }

    @Test
    @DisplayName("Visiting Report should trigger report generation (printing output)")
    public void testVisitReport() {
        // create a simple scenario with a game to report on.
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("attr1", 1));
        CreatePlayer createPlayer = new CreatePlayer("Alice", attributes);
        CreateGame createGame = new CreateGame("TestGame", Arrays.asList("Alice"), Arrays.asList(1000));
        Report report = new Report("TestGame");

        EvaluatorContext context = new EvaluatorContext();
        PokerEvaluatorVisitor visitor = new PokerEvaluatorVisitor();
        visitor.visit(createPlayer, context);
        visitor.visit(createGame, context);

        visitor.visit(report, context);
        // might extend this test by capturing System.out output to verify the report message.
    }

    // CreateHand, SimulateGames, SimulateHands, and UseStrategy
}

