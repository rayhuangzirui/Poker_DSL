package evaluator;

import ast.createHand.handConfig.CommunityCards;
import ast.createHand.handConfig.Flop;
import ast.createHand.handConfig.HoleCards;
import ast.createHand.handConfig.River;
import ast.createHand.handConfig.Turn;
import visitor.PokerBaseVisitor;
import libs.GameStateBuilder;
import libs.Card;
import visitor.PokerVisitor;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

/**
 * HandConfigVisitor is a helper visitor that updates a GameStateBuilder
 * based on the hand configuration AST nodes provided in a CREATE HAND command.
 * It converts DSL card representations (as Strings) into runtime Card objects
 * and calls the corresponding setters on the builder.
 */
public class HandConfigVisitor extends PokerBaseVisitor<GameStateBuilder, Void> {

    private GameStateBuilder builder;

    public HandConfigVisitor(GameStateBuilder builder) {
        this.builder = builder;
    }

    @Override
    public Void visit(HoleCards holeCards, GameStateBuilder builder) {
        Map<String, List<String>> playerHands = holeCards.getPlayerHands();
        List<Card> allHoleCards = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : playerHands.entrySet()) {
            for (String cardStr : entry.getValue()) {
                allHoleCards.add(new Card(cardStr));
            }
        }
        builder.setHoleCards(allHoleCards.toArray(new Card[0]));
        return null;
    }

    @Override
    public Void visit(Flop flop, GameStateBuilder builder) {
        Card[] flopCards = convertCards(flop.getCards());
        builder.setFlop(flopCards);
        return null;
    }

    @Override
    public Void visit(Turn turn, GameStateBuilder builder) {
        Card turnCard = convertCard(turn.getTurnCard());
        builder.setTurn(turnCard);
        return null;
    }


    @Override
    public Void visit(River river, GameStateBuilder builder) {
        Card riverCard = convertCard(river.getTurnCard());
        builder.setRiver(riverCard);
        return null;
    }

    @Override
    public Void visit(CommunityCards communityCards, GameStateBuilder builder) {
        Card[] community = convertCards(communityCards.getCards());
        builder.setFlop(community);
        return null;
    }

    // hlper methods to convert card representations.
    private Card[] convertCards(List<String> cardStrings) {
        Card[] cards = new Card[cardStrings.size()];
        for (int i = 0; i < cardStrings.size(); i++) {
            cards[i] = new Card(cardStrings.get(i));
        }
        return cards;
    }

    private Card convertCard(String cardString) {
        return new Card(cardString);
    }
}