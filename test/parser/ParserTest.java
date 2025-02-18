package parser;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.TokenStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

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
//        PokerParser.ProgramContext p = parseSlideExample();
//        assertEquals(2,p.children.size());
//        // why 4? Because ANTLR represents a special "EOF" (end of file) token as a final child of this node
//
//        assertInstanceOf(PokerParser.TitleContext.class, p.children.get(1));
//        PokerParser.TitleContext title = (PokerParser.TitleContext) p.children.get(1);
    }

}