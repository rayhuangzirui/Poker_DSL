package player;

import ast.createPlayer.Attribute;
import ast.createPlayer.CreatePlayer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;


import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class PlayerTest {
    CreatePlayer ast;

    @BeforeEach
    void setUp() {
        List<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("attr1", 1));
        attributes.add(new Attribute("attr2", 2));
        ast = new CreatePlayer("player1", attributes);
    }

    @Test
    void canCreatePlayer() {
        Player player = new Player(ast);
        assertEquals("player1", player.getName());
        assertEquals(1, player.getAttribute("attr1"));
        assertEquals(2, player.getAttribute("attr2"));
    }
}