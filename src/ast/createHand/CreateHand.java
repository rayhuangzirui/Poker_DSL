package ast.createHand;

import ast.createHand.handConfig.HandConfig;
import ast.Node;
import visitor.PokerVisitor;

import java.util.List;

public class CreateHand extends Node {
    private final String handName;
    private final List<HandConfig> handConfigs;

    public CreateHand(String handName, List<HandConfig> handConfigs) {
        this.handName = handName;
        this.handConfigs = handConfigs;
    }

    // No handConfigs
    public CreateHand(String handName) {
        this.handName = handName;
        this.handConfigs = null;
    }

    public String getHandName() {
        return handName;
    }

    public List<HandConfig> getHandConfigs() {
        return handConfigs;
    }

    @Override
    public <T, U> U accept(PokerVisitor<T, U> v, T t) {
        return v.visit(this, t);
    }
}
