package visitor;

import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import player.Player;

public class PlayerVisitor extends PokerBaseVisitor<Player, Void> {
    @Override
    public Void visit(CreatePlayer cp, Player player) {
        player.setName(cp.getName());
        for (Attribute a : cp.getAttributes()) {
            a.accept(this, player);
        }
        return null;
    }

    @Override
    public Void visit(Attribute a, Player player) {
        player.addAttribute(a.getName(), a.getValue());
        return null;
    }
}
