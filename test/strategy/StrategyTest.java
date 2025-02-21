package strategy;

import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import ast.createStrategy.CreateStrategy;
import ast.createStrategy.ElseStatement;
import ast.createStrategy.IfConditional;
import ast.createStrategy.action.ActionNode;
import ast.createStrategy.action.CompositeAction;
import ast.createStrategy.condition.CompositeCondition;
import ast.createStrategy.condition.Condition;
import ast.createStrategy.condition.*;
import libs.*;
import libs.exceptions.InvalidGameStateException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import player.IPlayer;
import player.Player;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class StrategyTest {
    private Player p1;
    private Player p2;
    private GameState defaultGS;

    @BeforeEach
    public void setUp() throws InvalidGameStateException {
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
        GameStateBuilder gsBuilder = new GameStateBuilder();
        gsBuilder.setPlayers(new IPlayer[]{p1, p2});
        gsBuilder.setBalances(new float[]{100, 200});
        defaultGS = gsBuilder.build();
    }

    @Test
    void testSimpleActionStrategy() {
        /*
        * Equivalent to:
        * CREATE STRATEGY S {
        *   call 10
        * }
         */
        ActionNode call = new ActionNode("call", 10);
        CompositeAction compositeAction = new CompositeAction(call);
        CreateStrategy ast = new CreateStrategy("oneAction", compositeAction);

        Strategy strategy = new Strategy(ast);


        Action strategyAction = strategy.decideAction(defaultGS, p1, 0);


        assertEquals(new Call(10), strategyAction);
    }


    @Test
    void testSimpleConditionalStrategy() {
        /*
         * Equivalent to:
         * CREATE STRATEGY S {
         *   if ( balance < 100) {
         *    allin
         *  } else {
         *   call any
         * }
         */
        ActionNode call = new ActionNode("call", -1);
        CompositeAction compositeActionCall = new CompositeAction(call);
        ActionNode allin = new ActionNode("allin", 0);
        CompositeAction compositeActionAllin = new CompositeAction(allin);


        Condition left = new Condition(new Attribute("balance", 101), new LT(), 100);
        CompositeCondition ifCondition = new CompositeCondition(left);

        IfConditional ifConditional = new IfConditional(ifCondition, compositeActionAllin);
        ElseStatement elseStatement = new ElseStatement(compositeActionCall);


        CreateStrategy ast = new CreateStrategy("conditionalAction", ifConditional, elseStatement);

        Strategy strategy = new Strategy(ast);

        Action strategyAction = strategy.decideAction(defaultGS, p2, 1);

        assertEquals(new AllIn(0), strategyAction);
    }


    @Test
    void testBuiltinProperties() {
        /*
         * Equivalent to:
         * CREATE STRATEGY S {
         *   if (balance < 100) {
         *    allin
         *  } else {
         *   call any
         * }
         */
        ActionNode call = new ActionNode("call", -1);
        CompositeAction compositeActionCall = new CompositeAction(call);
        ActionNode allin = new ActionNode("allin", 0);
        CompositeAction compositeActionAllin = new CompositeAction(allin);


        Condition left = new Condition(new Attribute("BALANCE", 101), new LT(), 100);
        CompositeCondition ifCondition = new CompositeCondition(left);

        IfConditional ifConditional = new IfConditional(ifCondition, compositeActionAllin);
        ElseStatement elseStatement = new ElseStatement(compositeActionCall);


        CreateStrategy ast = new CreateStrategy("conditionalAction", ifConditional, elseStatement);

        Strategy strategy = new Strategy(ast);

        Action strategyAction = strategy.decideAction(defaultGS, p2, 1);

        assertEquals(new Call(-1), strategyAction);
    }

}