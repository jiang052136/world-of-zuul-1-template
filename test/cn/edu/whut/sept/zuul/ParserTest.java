package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

public class ParserTest
{
    private Parser parserWithInput(String input)
    {
        InputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        return new Parser(new String[]{"go", "quit", "help", "look"}, in);
    }

    @Test
    public void testValidCommand()
    {
        Parser parser = parserWithInput("go east\n");
        Command command = parser.getCommand();
        assertEquals("go", command.getCommandWord());
        assertEquals("east", command.getSecondWord());
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    public void testUnknownCommandAndNoSecondWord()
    {
        Parser parser = parserWithInput("jump\nlook\n");
        Command unknown = parser.getCommand();
        assertTrue(unknown.isUnknown());

        Command look = parser.getCommand();
        assertEquals("look", look.getCommandWord());
        assertFalse(look.hasSecondWord());
    }

    @Test
    public void testCommandWords()
    {
        CommandWords words = new CommandWords(new String[]{"go", "quit"});
        assertTrue(words.isCommand("go"));
        assertFalse(words.isCommand("look"));
        assertFalse(words.isCommand(null));
    }
}
