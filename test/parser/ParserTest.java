package parser;

import libs.Node;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.TokenStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import ast.*;

import java.util.List;
public class ParserTest {

    PokerParser.ProgramContext parseSlideExample() {
        String slideInput = "Title: My Day\n" +
            "Table:\n" +
            "[Date | Time | Activity ]\n" +
            "[Sept 1 | 9am  | Get to school ]\n" +
            "[Sept 1 | 11am | Have lunch ]\n" +
            "\n" +
            "Table:\n" +
            "[Date | Lecture | Slides ]\n" +
            "[Sept 10 | Welcome to 410 | <a href=\"nowhere.html\">this goes nowhere</a>]\n" +
            "[Sept 15 | Final exam | Q&A slides will be posted]";
        PokerLexer lexer = new PokerLexer(CharStreams.fromString(slideInput));
        lexer.reset();
        TokenStream tokens = new CommonTokenStream(lexer);
        PokerParser parser = new PokerParser(tokens);
        return parser.program();
    }


    // Problem: ANTLR-generated classes can't be simply constructed (constructors require parameters related to details of the parsing algorithms)
    // Workaround: we let ANTLR's generated code build instances of its classes, and make simpler queries about them than equals()
    // (it's not even clear that there is a meaningful equals() method on parse tree nodes in the generated code)
    @Test
    void lectureExampleTest() {
        PokerParser.ProgramContext p = parseSlideExample();
        assertEquals(4,p.children.size());
        // why 4? Because ANTLR represents a special "EOF" (end of file) token as a final child of this node

        assertInstanceOf(PokerParser.TableContext.class, p.children.get(1));
        PokerParser.TableContext firstTable = (PokerParser.TableContext) p.children.get(1);

        assertEquals(4, firstTable.children.size()); // the initial "Table:" token is also a child (as it's part of the parser rule)
        assertInstanceOf(PokerParser.BoldrowContext.class, firstTable.children.get(1));

        PokerParser.BoldrowContext boldRow = (PokerParser.BoldrowContext) firstTable.children.get(1);
        assertEquals(1,boldRow.children.size());
        // it's 1 because the "boldrow: row" rule means a nesting of objects in the parse tree (not relevant to us)
    }

}