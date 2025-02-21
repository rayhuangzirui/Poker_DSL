package strategy;

import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import ast.createStrategy.action.ActionNode;
import ast.createStrategy.action.CompositeAction;
import libs.Action;
import libs.Call;
import libs.GameState;
import libs.GameStateBuilder;
import libs.exceptions.InvalidGameStateException;
import mock.PlayerMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import player.IPlayer;
import player.Player;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class StrategyTest {
    private GameStateBuilder gsBuilder;
    private Player p1;
    private Player p2;

    @BeforeEach
    public void setUp() {
        Attribute patience = new Attribute("patience", 50);
        Attribute happiness = new Attribute("happiness", 10);
        Attribute balance = new Attribute("bAlance", 99);
        p1 = new Player(new CreatePlayer("player1", new ArrayList<Attribute>() {{
            add(patience);
            add(happiness);
        }}));
        p2 = new Player(new CreatePlayer("player2", new ArrayList<Attribute>() {{
            add(patience);
            add(balance);
        }}));
        gsBuilder = new GameStateBuilder();
        gsBuilder.setPlayers(new IPlayer[]{p1, p2});
        gsBuilder.setBalances(new float[]{100, 200});
    }

    @Test
    void canCreatePlayer() throws InvalidGameStateException {
        ActionNode call = new ActionNode("call", 10);
        CompositeAction compositeAction = new CompositeAction(call);
        CreateStrategy ast = new CreateStrategy("oneAction", compositeAction);

        Strategy strategy = new Strategy(ast);

        GameState gs = gsBuilder.build();


        Action strategyAction = strategy.decideAction(gs, p1, 0);

        assertEquals(new Call(10), strategyAction);

    }
}