package ast;

import java.io.PrintWriter;

public class PlayerStrategy extends Node{
    private final String name;

    public PlayerStrategy(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public void evaluate(PrintWriter writer) {
        writer.println(name);
    }
}
